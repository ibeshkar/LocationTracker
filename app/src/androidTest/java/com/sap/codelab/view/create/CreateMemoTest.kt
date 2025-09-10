package com.sap.codelab.view.create

import android.Manifest
import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.sap.codelab.R
import com.sap.codelab.view.map.MapActivity
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class CreateMemoTest {

    @get:Rule
    val grantPerms: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_BACKGROUND_LOCATION,
        Manifest.permission.POST_NOTIFICATIONS
    )

    @Before
    fun init() {
        Intents.init()
    }
    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun createMemo_flow_updates_coordinates_label() {
        // Stub the MapActivity result
        val resultData = Intent().apply {
            putExtra("latitude", 48.137154)
            putExtra("longitude", 11.576124)
        }
        val result = Instrumentation.ActivityResult(Activity.RESULT_OK, resultData)
        intending(hasComponent(MapActivity::class.java.name)).respondWith(result)

        ActivityScenario.launch(CreateMemo::class.java)

        // Fill title & Description
        onView(withId(R.id.memo_title)).perform(typeText("Office"), closeSoftKeyboard())
        onView(withId(R.id.memo_description)).perform(typeText("Show me a notif at office"), closeSoftKeyboard())

        // Pick location (will get stubbed values)
        onView(withId(R.id.btnPickLocation)).perform(click())

        // Verify coordinates TextView updated
        onView(withId(R.id.tvCoords)).check(matches(withText(org.hamcrest.Matchers.containsString("Picked"))))

        // Save memo
        onView(withId(R.id.action_save)).perform(click())
    }
}