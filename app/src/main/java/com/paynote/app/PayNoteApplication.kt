package com.paynote.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * 应用入口 — 使用 Hilt 进行依赖注入
 */
@HiltAndroidApp
class PayNoteApplication : Application()
