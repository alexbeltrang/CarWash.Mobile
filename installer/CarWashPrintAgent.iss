#define AppName "CarWash Print Agent"
#define AppVersion "1.0.0"

[Setup]
AppId={{EA68B9F2-81BC-4A59-B033-2FC933F4B2D3}
AppName={#AppName}
AppVersion={#AppVersion}
DefaultDirName={autopf}\CarWashPrintAgent
DisableProgramGroupPage=yes
PrivilegesRequired=admin
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir=output
OutputBaseFilename=CarWashPrintAgent-Setup
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
UninstallDisplayName={#AppName}

[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"

[Files]
Source: "staging\agent\runtime\*"; DestDir: "{app}"; Excludes: "*.pdb"; Flags: recursesubdirs ignoreversion
Source: "staging\agent\setup\*"; DestDir: "{app}\setup"; Excludes: "*.pdb"; Flags: recursesubdirs ignoreversion
Source: "install-print-agent.ps1"; DestDir: "{app}"; Flags: ignoreversion
Source: "uninstall-print-agent.ps1"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{autoprograms}\CarWash Print Agent\Configurar agente"; Filename: "{app}\setup\Carwash.PrintAgent.Setup.exe"; Parameters: """{app}"""

[Run]
Filename: "{app}\setup\Carwash.PrintAgent.Setup.exe"; Parameters: """{app}"""; Description: "Configurar agente de impresión"; Flags: postinstall runasoriginaluser waituntilterminated skipifsilent

[UninstallRun]
Filename: "powershell.exe"; Parameters: "-NoProfile -ExecutionPolicy Bypass -File ""{app}\uninstall-print-agent.ps1"""; Flags: runhidden waituntilterminated; RunOnceId: "RemoveCarWashPrintAgent"
