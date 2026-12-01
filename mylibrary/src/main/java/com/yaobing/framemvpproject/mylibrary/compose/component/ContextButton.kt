package com.yaobing.framemvpproject.mylibrary.compose.component

import android.content.Context
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

/**
 * 自动注入Context的Button组件
 * 使用示例：
 * ContextButton(onClick = { context ->
 *     context.startActivity(EmptyComposeActivity::class.java)
 * }) {
 *     Text("跳转")
 * }
 */
@Composable
fun ContextButton(
    onClick: (Context) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val context = LocalContext.current
    Button(
        onClick = { onClick(context) },
        modifier = modifier,
        enabled = enabled,
        content = content
    )
}

/**
 * 带Intent构建的Button组件
 * 使用示例：
 * IntentButton(EmptyComposeActivity::class.java) {
 *     Text("跳转")
 * }
 */
@Composable
fun IntentButton(
    targetActivity: Class<*>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    intentBuilder: (android.content.Intent.() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val context = LocalContext.current
    Button(
        onClick = {
            val intent = android.content.Intent(context, targetActivity)
            intentBuilder?.let { intent.it() }
            context.startActivity(intent)
        },
        modifier = modifier,
        enabled = enabled,
        content = content
    )
}