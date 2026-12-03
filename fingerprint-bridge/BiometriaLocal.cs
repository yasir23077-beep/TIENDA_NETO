using System;
using System.IO;
using System.Net;
using System.Security.Cryptography;
using System.Text;
using System.Threading.Tasks;
using System.Web.Script.Serialization;
using System.Windows.Forms;
using AxZKFPEngXControl;

namespace NetoFingerprintBridge
{
    internal sealed class FingerprintWindow : Form
    {
        private readonly AxZKFPEngX sensor = new AxZKFPEngX();
        private readonly Label status = new Label();
        private readonly Button enroll = new Button();
        private readonly HttpListener http = new HttpListener();
        private readonly JavaScriptSerializer json = new JavaScriptSerializer();
        private TaskCompletionSource<bool> pending;
        private string operation;
        private string template9;
        private bool engineReady;
        private readonly string templatePath = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "NetoVentas", "fingerprint.dat");

        public FingerprintWindow()
        {
            Text = "Conector de huella · Sistema NETO";
            Width = 430; Height = 190; StartPosition = FormStartPosition.CenterScreen;
            status.AutoSize = false; status.Left = 18; status.Top = 18; status.Width = 380; status.Height = 58;
            status.Text = "Conector local iniciado. Registra una huella para habilitar las confirmaciones.";
            enroll.Text = "Registrar huella en este equipo"; enroll.Left = 18; enroll.Top = 90; enroll.Width = 250; enroll.Height = 34;
            enroll.Click += async (s, e) => await Enroll();
            Controls.Add(status); Controls.Add(enroll);
            sensor.BeginInit(); sensor.Left = 0; sensor.Top = 0; sensor.Width = 1; sensor.Height = 1;
            Controls.Add(sensor); sensor.EndInit();
            sensor.OnEnroll += CapturedEnroll;
            sensor.OnCapture += CapturedVerify;
            Load += (s, e) => StartBridge();
            FormClosing += (s, e) => { try { http.Stop(); http.Close(); } catch { } if (engineReady) sensor.EndEngine(); };
            LoadTemplate();
        }

        private void StartBridge()
        {
            try
            {
                if (sensor.InitEngine() != 0) { status.Text = "No se pudo iniciar el sensor. Revisa el lector y el controlador ZK."; return; }
                engineReady = true;
                sensor.FPEngineVersion = "9";
                http.Prefixes.Add("http://127.0.0.1:8765/");
                http.Start();
                Listen();
                status.Text = HasTemplate() ? "Lector listo. La huella está registrada en este equipo." : "Lector listo. Pulsa Registrar huella antes de usar confirmaciones.";
            }
            catch (Exception ex) { status.Text = "No se pudo iniciar el conector: " + ex.Message; }
        }

        private async Task Listen()
        {
            while (http.IsListening)
            {
                HttpListenerContext context;
                try { context = await http.GetContextAsync(); }
                catch { return; }
                ProcessRequest(context);
            }
        }

        private async Task ProcessRequest(HttpListenerContext context)
        {
            var req = context.Request; var res = context.Response;
            string origin = req.Headers["Origin"] ?? "";
            Uri parsed;
            bool allowed = origin == "http://localhost:5174" || origin == "http://127.0.0.1:5174";
            if (allowed) { res.Headers["Access-Control-Allow-Origin"] = origin; res.Headers["Vary"] = "Origin"; }
            res.Headers["Access-Control-Allow-Methods"] = "GET, POST, OPTIONS";
            res.Headers["Access-Control-Allow-Headers"] = "Content-Type";
            if (req.Headers["Access-Control-Request-Private-Network"] == "true") res.Headers["Access-Control-Allow-Private-Network"] = "true";
            res.Headers["Cache-Control"] = "no-store";
            if (req.HttpMethod == "OPTIONS") { res.StatusCode = allowed ? 204 : 403; res.Close(); return; }
            if (!allowed) { await Reply(res, 403, new { ok = false, message = "Origen no permitido." }); return; }
            string errorMessage = null;
            try
            {
                if (req.Url.AbsolutePath == "/status" && req.HttpMethod == "GET")
                { await Reply(res, 200, new { ready = engineReady, enrolled = HasTemplate(), message = engineReady ? "Lector listo" : "Sensor no iniciado" }); return; }
                if (req.Url.AbsolutePath == "/verify" && req.HttpMethod == "POST")
                {
                    if (!engineReady || !HasTemplate()) { await Reply(res, 409, new { ok = false, message = "El lector no está listo o falta registrar la huella." }); return; }
                    bool matched = await Verify();
                    await Reply(res, 200, new { ok = matched, message = matched ? "Huella verificada." : "La huella no coincide." }); return;
                }
                await Reply(res, 404, new { ok = false, message = "Ruta desconocida." });
            }
            catch (Exception ex) { errorMessage = ex.Message; }
            if (errorMessage != null) await Reply(res, 500, new { ok = false, message = errorMessage });
        }

        private async Task Enroll()
        {
            if (!engineReady) { SetStatus("No se detecta el sensor."); return; }
            if (pending != null) throw new InvalidOperationException("Ya hay una lectura en curso.");
            var done = new TaskCompletionSource<bool>(); pending = done; operation = "enroll";
            SetStatus("Registro iniciado: coloca el mismo dedo tres veces, levantándolo entre lecturas.");
            sensor.EnrollCount = 3; sensor.BeginEnroll();
            var completed = await Task.WhenAny(done.Task, Task.Delay(TimeSpan.FromSeconds(60)));
            if (completed != done.Task) { sensor.CancelEnroll(); pending = null; operation = null; SetStatus("Registro cancelado por tiempo agotado."); }
            else await done.Task;
        }

        private async Task<bool> Verify()
        {
            if (pending != null) throw new InvalidOperationException("Ya hay una lectura en curso.");
            var done = new TaskCompletionSource<bool>(); pending = done; operation = "verify";
            SetStatus("Coloca el dedo registrado en el lector."); sensor.BeginCapture();
            var completed = await Task.WhenAny(done.Task, Task.Delay(TimeSpan.FromSeconds(30)));
            if (completed != done.Task) { sensor.CancelCapture(); pending = null; operation = null; SetStatus("Lectura cancelada por tiempo agotado."); return false; }
            return await done.Task;
        }

        private void CapturedEnroll(object sender, IZKFPEngXEvents_OnEnrollEvent e)
        {
            if (operation != "enroll" || pending == null) return;
            if (!e.actionResult) { SetStatus("No se pudo registrar. Intenta de nuevo colocando el dedo completo."); return; }
            template9 = sensor.GetTemplateAsStringEx("9");
            if (String.IsNullOrWhiteSpace(template9)) { pending.TrySetException(new InvalidOperationException("El SDK no devolvió la plantilla.")); pending = null; return; }
            SaveTemplate(template9); operation = null; SetStatus("Huella registrada y protegida en este equipo.");
            pending.TrySetResult(true); pending = null;
        }

        private void CapturedVerify(object sender, IZKFPEngXEvents_OnCaptureEvent e)
        {
            if (operation != "verify" || pending == null) return;
            bool match = false;
            try
            {
                if (e.actionResult && !String.IsNullOrWhiteSpace(template9))
                {
                    string live = sensor.GetTemplateAsStringEx("9"); string registered = template9; bool changed = false;
                    match = !String.IsNullOrWhiteSpace(live) && sensor.VerFingerFromStr(ref registered, live, false, ref changed);
                }
                SetStatus(match ? "Huella verificada." : "La huella no coincide; puedes intentarlo otra vez.");
                pending.TrySetResult(match);
            }
            catch (Exception ex) { pending.TrySetException(ex); }
            finally { pending = null; operation = null; }
        }

        private bool HasTemplate() { return !String.IsNullOrWhiteSpace(template9); }
        private void LoadTemplate()
        {
            try { if (File.Exists(templatePath)) template9 = Encoding.UTF8.GetString(ProtectedData.Unprotect(File.ReadAllBytes(templatePath), null, DataProtectionScope.CurrentUser)); }
            catch { template9 = null; }
        }
        private void SaveTemplate(string value)
        {
            Directory.CreateDirectory(Path.GetDirectoryName(templatePath));
            byte[] protectedData = ProtectedData.Protect(Encoding.UTF8.GetBytes(value), null, DataProtectionScope.CurrentUser);
            File.WriteAllBytes(templatePath, protectedData); template9 = value;
        }
        private void SetStatus(string value) { if (InvokeRequired) BeginInvoke(new Action(() => status.Text = value)); else status.Text = value; }
        private async Task Reply(HttpListenerResponse response, int statusCode, object body)
        {
            byte[] bytes = Encoding.UTF8.GetBytes(json.Serialize(body)); response.StatusCode = statusCode;
            response.ContentType = "application/json; charset=utf-8"; response.ContentLength64 = bytes.Length;
            try { await response.OutputStream.WriteAsync(bytes, 0, bytes.Length); } finally { response.Close(); }
        }
    }

    internal static class Program
    {
        [STAThread]
        private static void Main() { Application.EnableVisualStyles(); Application.SetCompatibleTextRenderingDefault(false); Application.Run(new FingerprintWindow()); }
    }
}
