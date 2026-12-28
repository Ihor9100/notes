package io.github.ihor9100.notes.cmp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.UUID
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Needs the Firebase emulators to be running on the host computer. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class NotesFlowTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val email = "${UUID.randomUUID()}@example.com"
    private val password = "test-password"

    @Test
    fun signInCreateNoteAndSeeItInTheList() {
        ActivityScenario.launch(MainActivity::class.java).use {
            signOutIfNeeded()
            clickText("New here? Create an account")
            fillInCredentials()
            clickText("Create account")
            waitFor("Sign out")

            clickIcon("Sign out")
            fillInCredentials()
            clickText("Sign in")
            waitFor("Sign out")

            clickIcon("Add note")
            type("Title", "Shopping")
            type("Text", "Milk and bread")
            clickText("Save")

            compose.waitUntilExactlyOneExists(hasText("Shopping"), TIMEOUT)
            compose.onNodeWithText("Milk and bread", substring = true).assertExists()
        }
    }

    /** An earlier run can leave a user signed in. */
    private fun signOutIfNeeded() {
        val signOut = hasContentDescription("Sign out")
        compose.waitUntilExactlyOneExists(signOut or hasText("Sign in"), TIMEOUT)
        if (compose.onAllNodes(signOut).fetchSemanticsNodes().isNotEmpty()) clickIcon("Sign out")
    }

    private fun fillInCredentials() {
        type("Email", email)
        type("Password", password)
    }

    private fun type(label: String, value: String) {
        val field = hasText(label) and hasSetTextAction()
        compose.waitUntilExactlyOneExists(field, TIMEOUT)
        compose.onNode(field).performTextInput(value)
    }

    private fun waitFor(icon: String) = compose.waitUntilExactlyOneExists(hasContentDescription(icon), TIMEOUT)

    private fun clickIcon(description: String) {
        waitFor(description)
        compose.onNodeWithContentDescription(description).performClick()
    }

    private fun clickText(text: String) {
        compose.waitUntilExactlyOneExists(hasText(text), TIMEOUT)
        compose.onNodeWithText(text).performClick()
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
