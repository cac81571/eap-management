package com.eap.management.config;

import java.nio.file.Files;
import java.nio.file.Path;

import com.eap.management.process.Os;

public class EapSettings {
    private String home = "";
    private String configFile = "standalone.xml";
    private String bindAddress = "0.0.0.0";
    private int httpPort = 8080;
    private int managementPort = 9990;
    private int debugPort = 8787;
    private String extraArgs = "";
    private String consoleEncoding = "AUTO";
    private boolean consoleWindow = false;
    private DeployMode deployMode = DeployMode.DIRECTORY;
    private String managementUser = "";
    private String managementPassword = "";

    public Path homePath() {
        return home == null || home.isBlank() ? null : Path.of(home.trim());
    }

    public Path binDir() {
        Path homePath = homePath();
        return homePath == null ? null : homePath.resolve("bin");
    }

    public Path standaloneScript() {
        Path bin = binDir();
        if (bin == null) {
            return null;
        }
        return bin.resolve(Os.isWindows() ? "standalone.bat" : "standalone.sh");
    }

    public Path cliScript() {
        Path bin = binDir();
        if (bin == null) {
            return null;
        }
        return bin.resolve(Os.isWindows() ? "jboss-cli.bat" : "jboss-cli.sh");
    }

    public Path addUserScript() {
        Path bin = binDir();
        if (bin == null) {
            return null;
        }
        return bin.resolve(Os.isWindows() ? "add-user.bat" : "add-user.sh");
    }

    public Path deploymentsDir() {
        Path homePath = homePath();
        return homePath == null ? null : homePath.resolve("standalone").resolve("deployments");
    }

    public Path configurationDir() {
        Path homePath = homePath();
        return homePath == null ? null : homePath.resolve("standalone").resolve("configuration");
    }

    public Path standaloneConfPath() {
        Path bin = binDir();
        if (bin == null) {
            return Path.of(Os.isWindows() ? "standalone.conf.bat" : "standalone.conf");
        }
        return bin.resolve(Os.isWindows() ? "standalone.conf.bat" : "standalone.conf");
    }

    public Path configFilePath() {
        String name = getConfigFile();
        Path specified = Path.of(name);
        if (specified.isAbsolute()) {
            return specified;
        }
        Path dir = configurationDir();
        return dir == null ? specified : dir.resolve(name);
    }

    public boolean looksInstalled() {
        Path script = standaloneScript();
        return script != null && Files.isRegularFile(script);
    }

    public String managementHost() {
        String bind = bindAddress == null || bindAddress.isBlank() ? "127.0.0.1" : bindAddress.trim();
        if ("0.0.0.0".equals(bind) || "::".equals(bind)) {
            return "127.0.0.1";
        }
        return bind;
    }

    public String httpBaseUrl() {
        return "http://localhost:" + httpPort + "/";
    }

    public String managementUrl() {
        return "http://" + managementHost() + ":" + getManagementPort() + "/";
    }

    public String managementEndpoint() {
        return managementHost() + ":" + getManagementPort();
    }

    public String applicationUrl(String contextRoot) {
        String base = httpBaseUrl();
        if (contextRoot == null || contextRoot.isBlank()) {
            return base;
        }
        String ctx = contextRoot.startsWith("/") ? contextRoot.substring(1) : contextRoot;
        return base + ctx;
    }

    public String getHome() {
        return home;
    }

    public void setHome(String home) {
        this.home = home == null ? "" : home;
    }

    public String getConfigFile() {
        return configFile;
    }

    public void setConfigFile(String configFile) {
        this.configFile = configFile == null || configFile.isBlank() ? "standalone.xml" : configFile;
    }

    public String getBindAddress() {
        return bindAddress;
    }

    public void setBindAddress(String bindAddress) {
        this.bindAddress = bindAddress == null || bindAddress.isBlank() ? "0.0.0.0" : bindAddress;
    }

    public int getHttpPort() {
        return httpPort;
    }

    public void setHttpPort(int httpPort) {
        this.httpPort = httpPort;
    }

    public int getManagementPort() {
        return managementPort;
    }

    public void setManagementPort(int managementPort) {
        this.managementPort = managementPort;
    }

    public int getDebugPort() {
        return debugPort <= 0 ? 8787 : debugPort;
    }

    public void setDebugPort(int debugPort) {
        this.debugPort = debugPort <= 0 ? 8787 : debugPort;
    }

    public String getExtraArgs() {
        return extraArgs;
    }

    public void setExtraArgs(String extraArgs) {
        this.extraArgs = extraArgs == null ? "" : extraArgs;
    }

    public String getConsoleEncoding() {
        return consoleEncoding == null || consoleEncoding.isBlank() ? "AUTO" : consoleEncoding;
    }

    public void setConsoleEncoding(String consoleEncoding) {
        this.consoleEncoding = consoleEncoding == null || consoleEncoding.isBlank() ? "AUTO" : consoleEncoding;
    }

    public boolean isConsoleWindow() {
        return consoleWindow;
    }

    public void setConsoleWindow(boolean consoleWindow) {
        this.consoleWindow = consoleWindow;
    }

    public DeployMode getDeployMode() {
        return deployMode == null ? DeployMode.DIRECTORY : deployMode;
    }

    public void setDeployMode(DeployMode deployMode) {
        this.deployMode = deployMode == null ? DeployMode.DIRECTORY : deployMode;
    }

    /** jboss-cli に --user/--password を付けるか。両方そろっているときだけ true（未設定ならローカル認証）。 */
    public boolean hasManagementCredentials() {
        return managementUser != null && !managementUser.isBlank()
                && managementPassword != null && !managementPassword.isEmpty();
    }

    public String getManagementUser() {
        return managementUser == null ? "" : managementUser;
    }

    public void setManagementUser(String managementUser) {
        this.managementUser = managementUser == null ? "" : managementUser.trim();
    }

    public String getManagementPassword() {
        return managementPassword == null ? "" : managementPassword;
    }

    public void setManagementPassword(String managementPassword) {
        this.managementPassword = managementPassword == null ? "" : managementPassword;
    }
}
