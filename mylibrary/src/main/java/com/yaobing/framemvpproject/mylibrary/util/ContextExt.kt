package com.yaobing.framemvpproject.mylibrary.util

import android.content.Context
import android.content.Intent

/**
 * Context扩展函数工具类
 * 用于简化Activity跳转等常见操作
 */

/**
 * 简化Activity跳转
 * 使用示例：
 * context.startActivity(EmptyComposeActivity::class.java)
 */
fun Context.startActivity(clazz: Class<*>) {
    startActivity(Intent(this, clazz))
}

/**
 * 带参数的Activity跳转
 * 使用示例：
 * context.startActivity(EmptyComposeActivity::class.java) {
 *     putExtra("key", "value")
 *     putExtra("id", 123)
 * }
 */
fun Context.startActivity(clazz: Class<*>, block: Intent.() -> Unit) {
    startActivity(Intent(this, clazz).apply(block))
}

/**
 * 带返回结果的Activity跳转
 * 使用示例：
 * context.startActivityForResult(EmptyComposeActivity::class.java, REQUEST_CODE)
 */
fun Context.startActivityForResult(clazz: Class<*>, requestCode: Int) {
    // 注意：这个方法需要在Activity中使用
    if (this is android.app.Activity) {
        startActivityForResult(Intent(this, clazz), requestCode)
    }
}

/**
 * 带参数和返回结果的Activity跳转
 */
fun Context.startActivityForResult(clazz: Class<*>, requestCode: Int, block: Intent.() -> Unit) {
    if (this is android.app.Activity) {
        startActivityForResult(Intent(this, clazz).apply(block), requestCode)
    }
}