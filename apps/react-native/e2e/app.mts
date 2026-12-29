import { execFileSync, spawn } from 'node:child_process';
import { once } from 'node:events';
import path from 'node:path';
import { setTimeout } from 'node:timers/promises';

import { remote } from 'webdriverio';

const projectFolder = path.resolve(import.meta.dirname, '..');
const appId = 'io.github.ihor9100.notes.reactnative';
const port = Number(process.env.APPIUM_PORT ?? 4725);

export type App = Awaited<ReturnType<typeof openApp>>;

/** Starts Appium and opens the installed debug build on a running emulator or simulator. */
export async function openApp(platform: 'android' | 'ios') {
  const stopAppium = await startAppium();
  const driver = await remote({
    hostname: '127.0.0.1',
    port,
    logLevel: 'error',
    capabilities: platform === 'android' ? androidCapabilities() : iosCapabilities(),
  }).catch(async (error: unknown) => {
    await stopAppium();
    throw error;
  });

  const find = (label: string) => driver.$(`~${label}`);

  /** Uses the back key, because the sheet's own button is "Not now" at first and "Never" later. */
  const closeGooglePasswordSheet = async (timeout: number) => {
    const sheet = driver.$('android=new UiSelector().textStartsWith("Save password")');
    // It does not always appear.
    if (!(await sheet.waitForDisplayed({ timeout }).catch(() => false))) return;
    await driver.back();
    await sheet.waitForDisplayed({ reverse: true, timeout: 10_000 });
  };

  if (platform === 'android') {
    // Android asks for this in debug builds, which load their code from this computer.
    await driver.execute('mobile: changePermissions', {
      appPackage: appId,
      permissions: 'android.permission.ACCESS_LOCAL_NETWORK',
    });
    // It can still be open from an earlier run.
    await closeGooglePasswordSheet(1_000);
    await driver.execute('mobile: terminateApp', { appId });
    await driver.execute('mobile: activateApp', { appId });
  }

  return {
    driver,
    find,

    async isVisible(label: string, timeout = 3_000) {
      return find(label).waitForDisplayed({ timeout }).catch(() => false);
    },

    async tap(label: string) {
      await find(label).waitForDisplayed({ timeout: 15_000 });
      await find(label).click();
    },

    async type(label: string, value: string) {
      await find(label).waitForDisplayed({ timeout: 15_000 });
      await find(label).click();
      // Before the keyboard is up, iOS drops some of the letters.
      await driver.waitUntil(() => driver.isKeyboardShown(), { timeout: 15_000 });
      await find(label).setValue(value);
    },

    /** The phone offers to save the password some time after signing in, which covers the app. */
    async dismissSavePasswordPrompt() {
      if (platform === 'android') {
        await closeGooglePasswordSheet(10_000);
        return;
      }
      const alert = (args: object) => driver.execute('mobile: alert', args);
      const isShown = async () => {
        const buttons = await alert({ action: 'getButtons' }).catch(() => []);
        return (buttons as string[]).includes('Not Now');
      };
      if (!(await driver.waitUntil(isShown, { timeout: 15_000 }).catch(() => false))) return;
      // A tap while the prompt is still sliding in has no effect.
      const isGone = async () => {
        await alert({ action: 'dismiss', buttonLabel: 'Not Now' }).catch(() => {});
        return !(await isShown());
      };
      await driver.waitUntil(isGone, { interval: 1_000, timeout: 15_000 });
    },

    /** What a screen reader gets as the field's content. */
    async read(label: string) {
      return platform === 'android' ? find(label).getText() : find(label).getAttribute('value');
    },

    async close() {
      await driver.deleteSession();
      await stopAppium();
    },
  };
}

async function startAppium() {
  const appium = spawn(
    path.join(projectFolder, 'node_modules/.bin/appium'),
    ['server', '--address', '127.0.0.1', '--port', String(port), '--log-level', 'error'],
    // Appium looks for its drivers in this project.
    { env: { ...process.env, APPIUM_HOME: projectFolder }, stdio: 'inherit' },
  );
  const exited = once(appium, 'exit');
  while (!(await fetch(`http://127.0.0.1:${port}/status`).then((it) => it.ok, () => false))) {
    if (appium.exitCode !== null) throw new Error('Appium did not start');
    await setTimeout(500);
  }
  return async () => {
    appium.kill();
    await exited;
  };
}

function androidCapabilities(): WebdriverIO.Capabilities {
  return {
    platformName: 'Android',
    'appium:automationName': 'UiAutomator2',
    'appium:udid': process.env.DEVICE,
    'appium:appPackage': appId,
    'appium:appActivity': '.MainActivity',
    'appium:noReset': true,
    'appium:autoLaunch': false,
  };
}

function iosCapabilities(): WebdriverIO.Capabilities {
  return {
    platformName: 'iOS',
    'appium:automationName': 'XCUITest',
    'appium:udid': process.env.DEVICE ?? bootedSimulator(),
    'appium:bundleId': appId,
    'appium:noReset': true,
    'appium:forceAppLaunch': true,
    // The first run compiles Appium's helper app.
    'appium:wdaLaunchTimeout': 300_000,
  };
}

function bootedSimulator(): string {
  const output = execFileSync('xcrun', ['simctl', 'list', 'devices', 'booted', '--json'], { encoding: 'utf8' });
  const { devices } = JSON.parse(output) as { devices: Record<string, { udid: string }[]> };
  const [device] = Object.values(devices).flat();
  if (!device) throw new Error('Start an iPhone simulator first');
  return device.udid;
}
