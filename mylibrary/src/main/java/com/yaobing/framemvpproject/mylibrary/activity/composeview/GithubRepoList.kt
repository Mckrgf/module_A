package com.yaobing.framemvpproject.mylibrary.activity.composeview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yaobing.framemvpproject.mylibrary.data.RepoData
import com.yaobing.framemvpproject.mylibrary.network.APIService
import com.yaobing.module_middleware.network.Api
import com.yaobing.module_middleware.network.RxSchedulers
import io.reactivex.disposables.Disposable

/**
 * 仓库列表的数据持有者：放在 ViewModel 里，切 Pager 页 / 转屏都不会丢，也就不会重复请求
 */
class GithubRepoViewModel : ViewModel() {
    // 用 Compose 的 State 承载，Composable 读它就自动订阅重组
    var repos by mutableStateOf<List<RepoData>>(emptyList())
        private set
    var isLoading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    // 已经加载过的用户，用来做“加载过就不再请求”的判断
    private var loadedUser: String? = null
    private var disposable: Disposable? = null

    fun loadIfNeeded(userName: String) {
        if (loadedUser == userName) return // 同一个用户已加载过，直接返回，不走网络
        loadedUser = userName
        isLoading = true
        error = null
        disposable?.dispose() // 换用户时先掐掉上一次请求
        val service = Api.getInstance().retrofit.create(APIService::class.java)
        disposable = service.listReposRx(userName)
            .compose(RxSchedulers.io_main())
            .subscribe({ list ->
                isLoading = false
                repos = list
            }, { e ->
                isLoading = false
                error = e.message ?: "加载失败"
            })
    }

    // 需要强制刷新（下拉刷新）时调用
    fun refresh(userName: String) {
        loadedUser = null
        loadIfNeeded(userName)
    }

    override fun onCleared() {
        disposable?.dispose()
        disposable = null
    }
}

@Composable
fun GithubRepoList(
    userName: String = "Mckrgf",
    // viewModel() 取的是 Activity 级的实例，Pager 页销毁重建后拿到的还是同一个
    viewModel: GithubRepoViewModel = viewModel()
) {
    LaunchedEffect(userName) { viewModel.loadIfNeeded(userName) }

    val repos = viewModel.repos
    val isLoading = viewModel.isLoading
    val error = viewModel.error

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            error != null -> Text(
                text = "加载失败：$error",
                modifier = Modifier.align(Alignment.Center),
                color = Color.Gray
            )

            repos.isEmpty() -> Text(
                text = "暂无仓库",
                modifier = Modifier.align(Alignment.Center),
                color = Color.Gray
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(repos, key = { it.id }) { repo ->
                    RepoItem(repo)
                }
            }
        }
    }
}

@Composable
private fun RepoItem(repo: RepoData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // 仓库名
            Text(
                text = repo.name.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // 描述
            if (!repo.description.isNullOrEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = repo.description.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            // 底部信息行：语言 / star / fork
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!repo.language.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(languageColor(repo.language))
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = repo.language.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.DarkGray
                    )
                    Spacer(Modifier.width(16.dp))
                }
                Text(
                    text = "★ ${repo.stargazers_count}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFB300)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = "Fork ${repo.forks_count}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
    }
}

/** 按语言给个标志性颜色，参考 GitHub 官方配色 */
private fun languageColor(language: String?): Color = when (language) {
    "Java" -> Color(0xFFB07219)
    "Kotlin" -> Color(0xFFA97BFF)
    "C++" -> Color(0xFFF34B7D)
    "Python" -> Color(0xFF3572A5)
    "JavaScript" -> Color(0xFFF1E05A)
    "Dart" -> Color(0xFF00B4AB)
    "Go" -> Color(0xFF00ADD8)
    else -> Color(0xFF9E9E9E)
}
