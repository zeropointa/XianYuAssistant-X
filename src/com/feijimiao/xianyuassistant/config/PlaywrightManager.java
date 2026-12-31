/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.microsoft.playwright.Browser
 *  com.microsoft.playwright.Browser$NewContextOptions
 *  com.microsoft.playwright.BrowserContext
 *  com.microsoft.playwright.BrowserType$LaunchOptions
 *  com.microsoft.playwright.BrowserType$LaunchPersistentContextOptions
 *  com.microsoft.playwright.Playwright
 *  jakarta.annotation.PostConstruct
 *  jakarta.annotation.PreDestroy
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.core.io.ClassPathResource
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.config;

import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class PlaywrightManager {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(PlaywrightManager.class);
    private volatile Playwright playwright;
    private volatile Browser browser;
    private final ReentrantLock lock = new ReentrantLock();
    private volatile boolean initialized = false;
    @Autowired
    private BrowserFingerprintProvider fingerprintProvider;
    private final ConcurrentHashMap<Long, Semaphore> accountProfileLocks = new ConcurrentHashMap();
    private final Semaphore persistentContextSlots = new Semaphore(3, true);
    private static final String BROWSER_CACHE_DIR;

    private static String getJarDirectory() {
        String userDir = System.getProperty("user.dir", ".");
        try {
            String jarPath = PlaywrightManager.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
            if (jarPath == null || jarPath.isBlank()) {
                log.warn("Playwright\u8fd0\u884c\u4f4d\u7f6e\u672a\u63d0\u4f9b\u672c\u5730\u6587\u4ef6\u8def\u5f84\uff0c\u4f7f\u7528user.dir: {}", (Object)userDir);
                return userDir;
            }
            File jarFile = new File(jarPath);
            if (jarFile.isFile()) {
                return jarFile.getParent();
            }
            return jarFile.getAbsolutePath();
        }
        catch (Exception e) {
            log.warn("\u65e0\u6cd5\u83b7\u53d6JAR\u76ee\u5f55\uff0c\u4f7f\u7528user.dir: {}", (Object)userDir, (Object)e);
            return userDir;
        }
    }

    @PostConstruct
    public void init() {
        log.info("PlaywrightManager\u521d\u59cb\u5316\uff0c\u6d4f\u89c8\u5668\u7f13\u5b58\u76ee\u5f55: {}", (Object)BROWSER_CACHE_DIR);
    }

    public BrowserContext createContext() {
        this.lock.lock();
        try {
            this.ensureBrowserReady();
            Browser.NewContextOptions contextOptions = new Browser.NewContextOptions().setUserAgent(this.fingerprintProvider.getUserAgent()).setLocale("zh-CN");
            BrowserContext browserContext = this.installStealth(this.browser.newContext(contextOptions));
            return browserContext;
        }
        catch (Exception e) {
            log.error("\u521b\u5efaBrowserContext\u5931\u8d25\uff0c\u5c1d\u8bd5\u91cd\u5efa\u6d4f\u89c8\u5668\u5b9e\u4f8b", (Throwable)e);
            try {
                this.rebuild();
                Browser.NewContextOptions contextOptions = new Browser.NewContextOptions().setUserAgent(this.fingerprintProvider.getUserAgent()).setLocale("zh-CN");
                BrowserContext browserContext = this.installStealth(this.browser.newContext(contextOptions));
                return browserContext;
            }
            catch (Exception ex) {
                log.error("\u91cd\u5efa\u6d4f\u89c8\u5668\u540e\u4ecd\u7136\u5931\u8d25", (Throwable)ex);
                throw new RuntimeException("Playwright\u6d4f\u89c8\u5668\u4e0d\u53ef\u7528", ex);
            }
        }
        finally {
            this.lock.unlock();
        }
    }

    public ManagedPersistentContext openPersistentContextForAccount(Long accountId) {
        Semaphore accountLock = this.profileLock(accountId);
        this.acquireProfileLock(accountId, accountLock);
        boolean acquiredGlobalSlot = false;
        boolean ownershipTransferred = false;
        Playwright localPlaywright = null;
        BrowserContext context = null;
        try {
            this.persistentContextSlots.acquire();
            acquiredGlobalSlot = true;
            Path profileDir = this.resolveAccountProfileDir(accountId);
            localPlaywright = this.createPersistentPlaywright();
            BrowserType.LaunchPersistentContextOptions options = new BrowserType.LaunchPersistentContextOptions().setHeadless(true).setUserAgent(this.fingerprintProvider.getUserAgent()).setLocale("zh-CN").setArgs(List.of("--disable-blink-features=AutomationControlled", "--lang=zh-CN", "--no-sandbox", "--disable-dev-shm-usage"));
            context = localPlaywright.chromium().launchPersistentContext(profileDir, options);
            context = this.installStealth(context);
            ManagedPersistentContext managed = new ManagedPersistentContext(context, localPlaywright, this.persistentContextSlots, accountLock);
            ownershipTransferred = true;
            ManagedPersistentContext managedPersistentContext = managed;
            return managedPersistentContext;
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("\u7b49\u5f85\u5168\u5c40\u6301\u4e45\u5316\u6d4f\u89c8\u5668\u5e76\u53d1\u8bb8\u53ef\u65f6\u88ab\u4e2d\u65ad", e);
        }
        catch (Exception e) {
            if (context != null) {
                try {
                    context.close();
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            if (localPlaywright != null) {
                try {
                    localPlaywright.close();
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            throw new RuntimeException("\u521b\u5efa\u8d26\u53f7\u6301\u4e45\u5316\u6d4f\u89c8\u5668\u4e0a\u4e0b\u6587\u5931\u8d25", e);
        }
        finally {
            if (!ownershipTransferred) {
                if (acquiredGlobalSlot) {
                    this.persistentContextSlots.release();
                }
                accountLock.release();
            }
        }
    }

    @Deprecated
    public BrowserContext createPersistentContextForAccount(Long accountId) {
        ManagedPersistentContext managed = this.openPersistentContextForAccount(accountId);
        BrowserContext context = managed.context();
        context.onClose(ignored -> managed.closeAfterContextClosed());
        return context;
    }

    protected Playwright createPersistentPlaywright() {
        return Playwright.create();
    }

    public Path getAccountProfileDirectory(Long accountId) {
        this.profileLock(accountId);
        try {
            return this.resolveAccountProfileDir(accountId);
        }
        catch (Exception e) {
            throw new IllegalArgumentException("\u8d26\u53f7\u6d4f\u89c8\u5668\u76ee\u5f55\u65e0\u6548", e);
        }
    }

    public void deleteAccountProfileDirectory(Long accountId) {
        Semaphore accountLock = this.profileLock(accountId);
        this.acquireProfileLock(accountId, accountLock);
        try {
            Path configuredRoot = Paths.get(System.getProperty("user.dir"), "dbdata", "browser_profiles").toAbsolutePath().normalize();
            if (!Files.exists(configuredRoot, new LinkOption[0])) {
                return;
            }
            Path canonicalRoot = configuredRoot.toRealPath(new LinkOption[0]);
            Path target = canonicalRoot.resolve("account_" + accountId).normalize();
            if (target.equals(canonicalRoot) || !target.startsWith(canonicalRoot)) {
                throw new SecurityException("\u8d26\u53f7\u6d4f\u89c8\u5668\u76ee\u5f55\u8d85\u51fa\u5141\u8bb8\u6839\u76ee\u5f55");
            }
            if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
                return;
            }
            Path canonicalTarget = target.toRealPath(new LinkOption[0]);
            if (canonicalTarget.equals(canonicalRoot) || !canonicalTarget.startsWith(canonicalRoot)) {
                throw new SecurityException("\u8d26\u53f7\u6d4f\u89c8\u5668\u76ee\u5f55\u89e3\u6790\u540e\u8d85\u51fa\u5141\u8bb8\u6839\u76ee\u5f55");
            }
            Files.walkFileTree(canonicalTarget, (FileVisitor<? super Path>)new SimpleFileVisitor<Path>(this){

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path directory, IOException error) throws IOException {
                    if (error != null) {
                        throw error;
                    }
                    Files.delete(directory);
                    return FileVisitResult.CONTINUE;
                }
            });
            log.info("\u5df2\u5220\u9664\u8d26\u53f7\u6d4f\u89c8\u5668Profile: accountId={}", (Object)accountId);
        }
        catch (IOException e) {
            throw new IllegalStateException("\u5220\u9664\u8d26\u53f7\u6d4f\u89c8\u5668Profile\u5931\u8d25", e);
        }
        finally {
            accountLock.release();
        }
    }

    public <T> T withAccountProfileLock(Long accountId, Callable<T> action) {
        if (action == null) {
            throw new IllegalArgumentException("action\u4e0d\u80fd\u4e3a\u7a7a");
        }
        Semaphore accountLock = this.profileLock(accountId);
        this.acquireProfileLock(accountId, accountLock);
        try {
            T t = action.call();
            return t;
        }
        catch (RuntimeException e) {
            throw e;
        }
        catch (Exception e) {
            throw new RuntimeException("\u8d26\u53f7\u6d4f\u89c8\u5668Profile\u4efb\u52a1\u5931\u8d25", e);
        }
        finally {
            accountLock.release();
        }
    }

    private Semaphore profileLock(Long accountId) {
        if (accountId == null || accountId <= 0L) {
            throw new IllegalArgumentException("accountId\u5fc5\u987b\u5927\u4e8e0");
        }
        return this.accountProfileLocks.computeIfAbsent(accountId, ignored -> new Semaphore(1, true));
    }

    private void acquireProfileLock(Long accountId, Semaphore accountLock) {
        try {
            accountLock.acquire();
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("\u7b49\u5f85\u8d26\u53f7\u6d4f\u89c8\u5668Profile\u9501\u65f6\u88ab\u4e2d\u65ad: " + accountId, e);
        }
    }

    private Path resolveAccountProfileDir(Long accountId) throws Exception {
        Path root = Paths.get(System.getProperty("user.dir"), "dbdata", "browser_profiles").toAbsolutePath().normalize();
        Files.createDirectories(root, new FileAttribute[0]);
        Path canonicalRoot = root.toRealPath(new LinkOption[0]);
        Path profile = canonicalRoot.resolve("account_" + accountId).normalize();
        if (!profile.isAbsolute() || !profile.startsWith(canonicalRoot)) {
            throw new SecurityException("\u8d26\u53f7\u6d4f\u89c8\u5668\u76ee\u5f55\u8d85\u51fa\u5141\u8bb8\u6839\u76ee\u5f55");
        }
        Files.createDirectories(profile, new FileAttribute[0]);
        Path canonicalProfile = profile.toRealPath(new LinkOption[0]);
        if (!canonicalProfile.startsWith(canonicalRoot)) {
            throw new SecurityException("\u8d26\u53f7\u6d4f\u89c8\u5668\u76ee\u5f55\u89e3\u6790\u540e\u8d85\u51fa\u5141\u8bb8\u6839\u76ee\u5f55");
        }
        return canonicalProfile;
    }

    private BrowserContext installStealth(BrowserContext context) throws Exception {
        BrowserContext browserContext;
        block8: {
            InputStream input = new ClassPathResource("playwright/stealth.js").getInputStream();
            try {
                context.addInitScript(new String(input.readAllBytes(), StandardCharsets.UTF_8));
                browserContext = context;
                if (input == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (input != null) {
                        try {
                            input.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    context.close();
                    throw e;
                }
            }
            input.close();
        }
        return browserContext;
    }

    private void ensureBrowserReady() {
        if (this.browser != null && this.browser.isConnected()) {
            return;
        }
        log.info("Playwright\u6d4f\u89c8\u5668\u672a\u5c31\u7eea\u6216\u5df2\u65ad\u5f00\uff0c\u5f00\u59cb\u521d\u59cb\u5316...");
        this.doInit();
    }

    private void doInit() {
        try {
            if (this.playwright != null) {
                try {
                    this.playwright.close();
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            this.playwright = Playwright.create();
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(true);
            this.browser = this.playwright.chromium().launch(launchOptions);
            this.initialized = true;
            log.info("Playwright\u6d4f\u89c8\u5668\u521d\u59cb\u5316\u6210\u529f");
        }
        catch (Exception e) {
            log.error("Playwright\u6d4f\u89c8\u5668\u521d\u59cb\u5316\u5931\u8d25", (Throwable)e);
            this.initialized = false;
            throw new RuntimeException("Playwright\u6d4f\u89c8\u5668\u521d\u59cb\u5316\u5931\u8d25", e);
        }
    }

    private void rebuild() {
        log.info("\u91cd\u5efaPlaywright\u6d4f\u89c8\u5668\u5b9e\u4f8b...");
        this.closeQuietly();
        this.doInit();
    }

    private void closeQuietly() {
        try {
            if (this.browser != null) {
                this.browser.close();
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        try {
            if (this.playwright != null) {
                this.playwright.close();
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.browser = null;
        this.playwright = null;
        this.initialized = false;
    }

    @PreDestroy
    public void destroy() {
        log.info("PlaywrightManager\u9500\u6bc1\uff0c\u5173\u95ed\u6d4f\u89c8\u5668\u8d44\u6e90...");
        this.lock.lock();
        try {
            this.closeQuietly();
        }
        finally {
            this.lock.unlock();
        }
        log.info("PlaywrightManager\u5df2\u9500\u6bc1");
    }

    public boolean isInitialized() {
        return this.initialized && this.browser != null && this.browser.isConnected();
    }

    public void cleanTempFiles() {
        try {
            Path tmpDir = Paths.get(System.getProperty("java.io.tmpdir"), new String[0]);
            long now = System.currentTimeMillis();
            long thresholdMs = TimeUnit.HOURS.toMillis(1L);
            long[] deletedCount = new long[]{0L};
            long[] deletedSize = new long[]{0L};
            Files.list(tmpDir).filter(path -> {
                String name = path.getFileName().toString();
                return name.startsWith("playwright") || name.contains("chromium") || name.startsWith("core.") || name.endsWith(".pipe") || name.endsWith(".sock");
            }).forEach(path -> {
                try {
                    File file = path.toFile();
                    if (file.isDirectory()) {
                        long dirSize = this.deleteDirectory(file);
                        deletedCount[0] = deletedCount[0] + 1L;
                        deletedSize[0] = deletedSize[0] + dirSize;
                    } else {
                        long fileAge = now - file.lastModified();
                        if (fileAge > thresholdMs) {
                            long fileSize = file.length();
                            if (file.delete()) {
                                deletedCount[0] = deletedCount[0] + 1L;
                                deletedSize[0] = deletedSize[0] + fileSize;
                            }
                        }
                    }
                }
                catch (Exception exception) {
                    // empty catch block
                }
            });
            if (deletedCount[0] > 0L) {
                log.info("\u6e05\u7406Playwright\u4e34\u65f6\u6587\u4ef6: {}\u4e2a\u6587\u4ef6, \u91ca\u653e\u7a7a\u95f4: {}KB", (Object)deletedCount[0], (Object)(deletedSize[0] / 1024L));
            }
        }
        catch (Exception e) {
            log.warn("\u6e05\u7406Playwright\u4e34\u65f6\u6587\u4ef6\u5931\u8d25", (Throwable)e);
        }
    }

    private long deleteDirectory(File directory) {
        long totalSize = 0L;
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    totalSize += this.deleteDirectory(file);
                    continue;
                }
                totalSize += file.length();
                file.delete();
            }
        }
        directory.delete();
        return totalSize;
    }

    static {
        String jarDir = PlaywrightManager.getJarDirectory();
        BROWSER_CACHE_DIR = jarDir + File.separator + "ms-playwright";
        System.setProperty("PLAYWRIGHT_BROWSERS_PATH", BROWSER_CACHE_DIR);
        log.info("Playwright\u6d4f\u89c8\u5668\u7f13\u5b58\u76ee\u5f55: {}", (Object)BROWSER_CACHE_DIR);
    }

    public static final class ManagedPersistentContext
    implements AutoCloseable {
        private final BrowserContext context;
        private final Playwright playwright;
        private final Semaphore globalSlots;
        private final Semaphore accountLock;
        private final AtomicBoolean closed = new AtomicBoolean();

        private ManagedPersistentContext(BrowserContext context, Playwright playwright, Semaphore globalSlots, Semaphore accountLock) {
            this.context = context;
            this.playwright = playwright;
            this.globalSlots = globalSlots;
            this.accountLock = accountLock;
        }

        public BrowserContext context() {
            return this.context;
        }

        @Override
        public void close() {
            this.closeResources(false);
        }

        private void closeAfterContextClosed() {
            this.closeResources(true);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        private void closeResources(boolean contextAlreadyClosed) {
            if (!this.closed.compareAndSet(false, true)) {
                return;
            }
            try {
                if (contextAlreadyClosed) return;
                this.context.close();
                return;
            }
            catch (Exception e) {
                log.warn("\u5173\u95ed\u6301\u4e45\u5316BrowserContext\u5931\u8d25", (Throwable)e);
                return;
            }
            finally {
                try {
                    this.playwright.close();
                }
                catch (Exception e) {
                    log.warn("\u5173\u95ed\u6301\u4e45\u5316Playwright\u5b9e\u4f8b\u5931\u8d25", (Throwable)e);
                }
                finally {
                    this.globalSlots.release();
                    this.accountLock.release();
                }
            }
        }
    }
}

