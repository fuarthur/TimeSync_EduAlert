package com.ams.timesyncedualert.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ams.timesyncedualert.R
import com.ams.timesyncedualert.model.Course
import com.ams.timesyncedualert.model.courseAtPeriod
import com.ams.timesyncedualert.utils.FileHandler
import com.ams.timesyncedualert.utils.NotificationHelper
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.*

class HomepageActivity : AppCompatActivity() {
    private val mCountdown by lazy { findViewById<TextView>(R.id.countdown) }
    private val mNextPeriod1 by lazy { findViewById<TextView>(R.id.next_period1) }
    private val mNextPeriod2 by lazy { findViewById<TextView>(R.id.next_period2) }
    private val mNextPeriod3 by lazy { findViewById<TextView>(R.id.next_period3) }
    private var currentPeriod: Int = 1
    private val context: Context = this
    private lateinit var timeTable: Map<String, List<Int>>
    private lateinit var courseList: List<Course>
    private val nextCourse get() = courseList.courseAtPeriod(currentPeriod)
    private lateinit var bottomNavigation: BottomNavigationView
    private var timer: Timer? = null
    private val timePreset = 10 // Assuming this is a constant value
    private lateinit var homeItem: MenuItem
    private lateinit var scheduleItem: MenuItem
    private lateinit var settingItem: MenuItem


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_homepage)

        getTimeTableAndCourseList()
        updateCurrentPeriod()
        updateUI()
        countDownTick()

        bottomNavigation = findViewById(R.id.bottom_navi)
        homeItem = bottomNavigation.menu.findItem(R.id.navigation_Home)
        scheduleItem = bottomNavigation.menu.findItem(R.id.navigation_Schedule)
        settingItem = bottomNavigation.menu.findItem(R.id.navigation_Setting)

        updatenavi()

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_Home -> {
                    updatenavi()
                    // 处理导航到 Home 页面的逻辑
                }

                R.id.navigation_Schedule -> {
                    updatenavi()
                    navigateToSchedule()
                    // 处理导航到 Schedule 页面的逻辑
                }

                R.id.navigation_Setting -> {
                    updatenavi()
                    navigateToSetting()
                    // 处理导航到 Setting 页面的逻辑
                }
            }
            true
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    private fun updateUI() {
        mCountdown.text = timeDiff().toString()
        setNextPeriodText(mNextPeriod1, nextCourse)
        setNextPeriodText(mNextPeriod2, courseList.courseAtPeriod(currentPeriod + 1))
        setNextPeriodText(mNextPeriod3, courseList.courseAtPeriod(currentPeriod + 2))
    }

    private fun setNextPeriodText(view: TextView, course: Course?) {
        view.text = if (course == null) "N/A" else formatCourseText(course)
    }

    private fun formatCourseText(course: Course): String {
        return "${course.name} at ${course.classroom}"
    }

    private fun updateCurrentPeriod() {
        val now = Calendar.getInstance()
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val minute = now.get(Calendar.MINUTE)

        var cPeriod = -1
        for ((period, time) in timeTable) {
            val periodHour = time[0]
            val periodMinute = time[1]
            if ((hour < periodHour) || (hour == periodHour && minute < periodMinute)) {
                cPeriod = period.toInt()
                break
            }
        }
        currentPeriod = cPeriod
    }

    private fun navigateToSchedule() {
        startActivity(Intent(this, ScheduleActivity::class.java))
        finish()
    }

    private fun navigateToSetting() {
        startActivity(Intent(this, SettingActivity::class.java))
        finish()
    }

    private fun timeDiff(): Int {
        val calendar = Calendar.getInstance()

        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val currentTimeNum = hour * 60 + minute
        if (nextCourse == null) {
            return -1
        }
        val hourTime = timeTable[currentPeriod.toString()]!![0]
        val minuteTime = timeTable[currentPeriod.toString()]!![1]
        val nextTimeNum = hourTime * 60 + minuteTime
        return nextTimeNum - currentTimeNum
    }

    private fun countDownTick() {
        val countdownValue = timeDiff()
        if (countdownValue <= 0) {
            mCountdown.text = "N/A"
            return
        }

        timer = Timer().apply {
            scheduleAtFixedRate(object : TimerTask() {
                var countdown = countdownValue

                override fun run() {
                    runOnUiThread {
                        updateCountdownDisplay(countdown)
                        countdown--
                        if (countdown <= 0) cancel()
                    }
                }
            }, 0, 60 * 1000)
        }
    }

    private fun updateCountdownDisplay(minutes: Int) {
        val displayText = "$minutes min"
        mCountdown.text = displayText
        if (minutes == timePreset) sendNotification()
    }

    private fun sendNotification() {
        nextCourse?.let {
            val title = "${it.name} at room ${it.classroom}"
            val content = "Your class ${it.name} will begin in $timePreset minutes."
            NotificationHelper.sendNotification(context, title, content)
        }
    }

    private fun getTimeTableAndCourseList() {
        val now = Calendar.getInstance()
        val weekday: Int = (now.get(Calendar.DAY_OF_WEEK) - 1)
        timeTable = when (weekday) {
            1 -> FileHandler.AssetsHandler.readJsonFile(context, "schedule_monday.json")
            2 -> FileHandler.AssetsHandler.readJsonFile(context, "schedule_tuesday.json")
            else -> FileHandler.AssetsHandler.readJsonFile(context, "schedule_rest.json")
        }
        courseList = FileHandler.CourseHandler.filterCoursesByWeekDay(
            FileHandler.CourseHandler.readCourseList(context.filesDir.toString()),
            weekday
        )
    }

    private fun updatenavi() {
        homeItem.setIcon(R.drawable.home_selected)
        scheduleItem.setIcon(R.drawable.schedule_idle)
        settingItem.setIcon(R.drawable.setting_idle)
    }
}
