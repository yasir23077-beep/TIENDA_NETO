$ErrorActionPreference = 'Continue'
$env:JAVA_TOOL_OPTIONS = '-Duser.home=C:\Users\HPVICT~1'
$mvn = 'C:\Users\HP VICTUS\Downloads\apache-maven-3.10.0-bin\apache-maven-3.10.0\bin\mvn.cmd'
& $mvn spring-boot:run
