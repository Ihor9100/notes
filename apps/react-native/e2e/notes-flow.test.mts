import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';

import { type App, openApp } from './app.mts';
import { type Account, createAccount, deleteAccount, noteTitles } from './emulators.mts';

let account: Account;
let app: App;

before(async () => {
  // Not through the app, because iOS covers the sign-up form with its own password suggestion.
  account = await createAccount();
  app = await openApp(process.env.PLATFORM === 'ios' ? 'ios' : 'android');
});

after(async () => {
  await app?.close();
  if (account) await deleteAccount(account);
});

test('sign in, create a note and see it in the list', async () => {
  // An earlier run can leave a user signed in.
  await app.driver.waitUntil(
    async () => (await app.isVisible('Email', 500)) || (await app.isVisible('Sign out', 500)),
    { timeout: 60_000, timeoutMsg: 'The app did not start' },
  );
  if (await app.isVisible('Sign out', 500)) await app.tap('Sign out');
  await app.type('Email', account.email);
  await app.type('Password', account.password);
  assert.equal(await app.read('Email'), account.email, 'Letters got lost');
  assert.notEqual(await app.read('Password'), account.password, 'Screen readers can read the password');
  await app.tap('Sign in');
  await app.dismissSavePasswordPrompt();

  await app.tap('Add note');
  await app.type('Title', 'Shopping');
  await app.type('Text', 'Milk and bread');
  await app.tap('Save');

  const row = app.driver.$(
    app.driver.isIOS
      ? '-ios predicate string:type == "XCUIElementTypeButton" AND label CONTAINS "Shopping" AND label CONTAINS "Milk and bread"'
      : 'android=new UiSelector().descriptionMatches("(?s)Shopping.*Milk and bread.*")',
  );
  await row.waitForDisplayed({ timeout: 15_000 });

  // The list also shows notes that are only saved on the phone, so ask the server too.
  await app.driver.waitUntil(async () => (await noteTitles(account)).includes('Shopping'), {
    timeout: 15_000,
    timeoutMsg: 'The note never reached the server',
  });
});
