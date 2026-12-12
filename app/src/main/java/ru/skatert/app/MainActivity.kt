package ru.skatert.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

private val Navy = Color(0xFF263B52)
private val Cream = Color(0xFFF5EFE4)
private val Caramel = Color(0xFFB8794D)
private val Blue = Color(0xFFA9BDCA)
private val Mist = Color(0xFFE2E9EC)
private val Ink = Color(0xFF292D32)

data class Recipe(val id: Int, val title: String, val category: String, val time: String,
    val author: String, val description: String, val ingredients: List<String>, val steps: List<String>, val saved: Boolean = false)
data class AppState(val tab: Int = 0, val recipes: List<Recipe> = sampleRecipes(), val selected: Recipe? = null,
    val query: String = "", val notice: String? = null,
    val posts: List<String> = listOf("Как добиться хрустящей корочки у картофеля?", "Поделитесь любимым рецептом теста для пиццы", "Совет: дайте мясу отдохнуть после приготовления."))

private fun sampleRecipes() = listOf(
    Recipe(1, "Тёплый яблочный пирог", "Выпечка", "55 мин", "Анна", "Нежный домашний пирог с корицей — для уютного вечера за одним столом.",
        listOf("Яблоки — 3 шт.", "Мука — 220 г", "Яйца — 2 шт.", "Сахар — 120 г", "Корица — 1 ч. л."),
        listOf("Нарежьте яблоки тонкими дольками.", "Смешайте яйца, сахар и муку до однородности.", "Выложите тесто в форму, добавьте яблоки и корицу.", "Выпекайте при 180 °C около 40 минут.")),
    Recipe(2, "Крем-суп из тыквы", "Первые блюда", "35 мин", "Мария", "Бархатистый суп с мягким сливочным вкусом.",
        listOf("Тыква — 500 г", "Лук — 1 шт.", "Овощной бульон — 600 мл", "Сливки — 100 мл"),
        listOf("Нарежьте тыкву и лук.", "Потушите овощи до мягкости.", "Добавьте бульон и варите 15 минут.", "Пробейте блендером, влейте сливки.")),
    Recipe(3, "Лимонад с мятой", "Напитки", "10 мин", "Илья", "Освежающий домашний лимонад с лимоном и свежей мятой.",
        listOf("Лимоны — 2 шт.", "Вода — 1 л", "Мята — 1 пучок", "Мёд — 2 ст. л."),
        listOf("Выжмите сок лимонов.", "Добавьте воду и мёд.", "Положите мяту и лёд, перемешайте.")))

class KitchenViewModel : ViewModel() {
    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state
    fun tab(v: Int) { _state.update { it.copy(tab = v, selected = null, notice = null) } }
    fun query(v: String) { _state.update { it.copy(query = v) } }
    fun select(r: Recipe) { _state.update { it.copy(selected = r) } }
    fun back() { _state.update { it.copy(selected = null) } }
    fun toggleSaved(id: Int) { _state.update { s -> s.copy(recipes = s.recipes.map { if (it.id == id) it.copy(saved = !it.saved) else it }) } }
    fun addRecipe(title: String, description: String, ingredients: String, steps: String) {
        if (title.isBlank()) { notice("Введите название рецепта"); return }
        val recipe = Recipe((state.value.recipes.maxOfOrNull { it.id } ?: 0) + 1, title.trim(), "Мои рецепты", "—", "Вы",
            description.ifBlank { "Домашний рецепт" }, ingredients.lines().filter { it.isNotBlank() }, steps.lines().filter { it.isNotBlank() })
        _state.update { it.copy(recipes = listOf(recipe) + it.recipes, tab = 1, selected = recipe, notice = "Рецепт сохранён на устройстве") }
    }
    fun notice(v: String) { _state.update { it.copy(notice = v) } }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { SkatertApp() } }
}

@Composable fun SkatertApp(vm: KitchenViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Caramel, background = Cream, surface = Cream, onSurface = Ink)) {
        Surface(Modifier.fillMaxSize(), color = Cream) {
            Column {
                if (state.selected != null) RecipeDetail(state.selected!!, vm) else {
                    Box(Modifier.weight(1f)) {
                        when (state.tab) {
                            0 -> HomeScreen(state, vm); 1 -> CatalogScreen(state, vm); 2 -> CreateScreen(vm); 3 -> CommunityScreen(state, vm); else -> ProfileScreen(state, vm)
                        }
                    }
                    BottomBar(state.tab, vm)
                }
            }
            state.notice?.takeIf { it.isNotBlank() }?.let { msg ->
                LaunchedEffect(msg) { kotlinx.coroutines.delay(2200); vm.notice("") }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(bottom = 78.dp)) {
                        Text(msg, color = Color.White, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
                    }
                }
            }
        }
    }
}

@Composable private fun Header(kicker: String, title: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 16.dp)) {
        Text(kicker.uppercase(), color = Caramel, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Text(title, color = Navy, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
        Spacer(Modifier.height(10.dp)); Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(Blue)); Text("  ❧  ", color = Caramel, fontSize = 18.sp); Box(Modifier.weight(1f).height(1.dp).background(Blue))
        }
    }
}

@Composable private fun HomeScreen(s: AppState, vm: KitchenViewModel) {
    LazyColumn(Modifier.fillMaxSize()) {
        item { Header("Кулинарная гостиная", "Добро пожаловать\nза общий стол") }
        item { Column(Modifier.padding(horizontal = 20.dp)) {
            Text("РЕЦЕПТ ДНЯ", color = Caramel, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(8.dp)); FeaturedRecipe(s.recipes.first(), vm); Spacer(Modifier.height(22.dp))
            Text("Вдохновение на сегодня", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Небольшие идеи для больших удовольствий.", color = Ink.copy(alpha = .7f), fontSize = 14.sp); Spacer(Modifier.height(12.dp))
        } }
        items(s.recipes.drop(1)) { RecipeRow(it, vm) }
        item { Text("СООБЩЕСТВО", color = Caramel, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(22.dp)) }
        items(s.posts.take(2)) { PostCard(it) }; item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable private fun FeaturedRecipe(r: Recipe, vm: KitchenViewModel) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Navy).clickable { vm.select(r) }) {
        Box(Modifier.fillMaxWidth().height(150.dp).background(Blue), contentAlignment = Alignment.Center) {
            Text("✿", fontSize = 54.sp, color = Color.White)
            Text(r.category.uppercase(), color = Navy, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp).background(Cream, RoundedCornerShape(6.dp)).padding(8.dp))
        }
        Column(Modifier.padding(16.dp)) {
            Text(r.title, color = Cream, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("${r.time}  ·  Автор: ${r.author}", color = Cream.copy(alpha = .8f), fontSize = 12.sp)
            Spacer(Modifier.height(8.dp)); Text(r.description, color = Cream.copy(alpha = .9f), fontSize = 14.sp, maxLines = 2)
        }
    }
}

@Composable private fun CatalogScreen(s: AppState, vm: KitchenViewModel) {
    Column(Modifier.fillMaxSize()) {
        Header("Коллекция вкусов", "Рецепты")
        OutlinedTextField(value = s.query, onValueChange = vm::query, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            placeholder = { Text("Название, ингредиент, автор") }, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(14.dp), singleLine = true)
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Все", "Блюда", "Выпечка", "Десерты", "Напитки").forEach { AssistChip(onClick = { vm.query(if (it == "Все") "" else it) }, label = { Text(it) }) }
        }
        val filtered = s.recipes.filter { "${it.title} ${it.category} ${it.author} ${it.ingredients.joinToString()}".contains(s.query, true) }
        LazyColumn(Modifier.weight(1f)) { items(filtered) { RecipeRow(it, vm) }; if (filtered.isEmpty()) item { Text("Ничего не найдено. Попробуйте другой запрос.", modifier = Modifier.padding(24.dp), color = Ink) } }
    }
}

@Composable private fun RecipeRow(r: Recipe, vm: KitchenViewModel) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 7.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .72f))
        .clickable { vm.select(r) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(76.dp).clip(RoundedCornerShape(12.dp)).background(Mist), contentAlignment = Alignment.Center) { Text("✿", color = Caramel, fontSize = 30.sp) }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(r.category.uppercase(), color = Caramel, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(r.title, color = Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("${r.time} · ${r.author}", color = Ink.copy(alpha = .65f), fontSize = 12.sp)
        }
        IconButton(onClick = { vm.toggleSaved(r.id) }) { Icon(if (r.saved) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = Caramel) }
    }
}

@Composable private fun RecipeDetail(r: Recipe, vm: KitchenViewModel) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = vm::back) { Icon(Icons.Default.ArrowBack, null, tint = Navy) }; Text("РЕЦЕПТ", color = Caramel, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Spacer(Modifier.weight(1f)); IconButton(onClick = { vm.toggleSaved(r.id); vm.notice(if (r.saved) "Удалено из избранного" else "Добавлено в избранное") }) {
                Icon(if (r.saved) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = Caramel)
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            Box(Modifier.fillMaxWidth().height(175.dp).clip(RoundedCornerShape(18.dp)).background(Blue), contentAlignment = Alignment.Center) { Text("✿", fontSize = 68.sp, color = Color.White) }
            Spacer(Modifier.height(16.dp)); Text(r.category.uppercase(), color = Caramel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(r.title, color = Navy, fontSize = 30.sp, fontWeight = FontWeight.Bold); Text("Автор: ${r.author}  ·  ${r.time}", color = Ink.copy(alpha = .65f))
            Spacer(Modifier.height(12.dp)); Text(r.description, color = Ink, fontSize = 16.sp)
            Spacer(Modifier.height(24.dp)); Text("Ингредиенты", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            r.ingredients.forEach { Text("•  $it", modifier = Modifier.padding(vertical = 5.dp), color = Ink) }
            Spacer(Modifier.height(22.dp)); Text("Приготовление", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            r.steps.forEachIndexed { i, step -> Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.Top) { Text("${i + 1}", color = Caramel, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp)); Text(step, color = Ink) } }
            Spacer(Modifier.height(30.dp)); OutlinedButton(onClick = { vm.notice("Комментарии будут доступны после подключения аккаунта") }, modifier = Modifier.fillMaxWidth()) { Text("Обсудить рецепт") }; Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable private fun CreateScreen(vm: KitchenViewModel) {
    var title by remember { mutableStateOf("") }; var description by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }; var steps by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Header("Поделитесь своим", "Новый рецепт")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            FormField("Название рецепта", title, { title = it }, "Например, бабушкин пирог")
            FormField("Описание", description, { description = it }, "Расскажите о блюде", 3)
            FormField("Ингредиенты", ingredients, { ingredients = it }, "Каждый ингредиент с новой строки", 5)
            FormField("Этапы приготовления", steps, { steps = it }, "Каждый этап с новой строки", 5)
            Text("Фото и видео можно будет добавить после подключения облачного хранилища.", color = Ink.copy(alpha = .65f), fontSize = 12.sp, modifier = Modifier.padding(vertical = 10.dp))
            Button(onClick = { vm.addRecipe(title, description, ingredients, steps) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Caramel), shape = RoundedCornerShape(12.dp)) { Text("Сохранить рецепт", modifier = Modifier.padding(6.dp)) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable private fun FormField(label: String, value: String, onChange: (String) -> Unit, hint: String, lines: Int = 1) {
    Column(Modifier.padding(bottom = 12.dp)) {
        Text(label, color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        OutlinedTextField(value, onChange, modifier = Modifier.fillMaxWidth(), placeholder = { Text(hint, fontSize = 13.sp) },
            minLines = lines, maxLines = if (lines == 1) 1 else lines + 2, shape = RoundedCornerShape(12.dp))
    }
}

@Composable private fun CommunityScreen(s: AppState, vm: KitchenViewModel) {
    var draft by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Header("За одним столом", "Общение")
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(draft, { draft = it }, modifier = Modifier.weight(1f), placeholder = { Text("Задать вопрос или поделиться советом") }, shape = RoundedCornerShape(12.dp))
            IconButton(onClick = { if (draft.isNotBlank()) { vm.notice("Публикация сохранена в демо-ленте"); draft = "" } }) { Icon(Icons.Default.Send, null, tint = Caramel) }
        }
        LazyColumn { items(s.posts) { PostCard(it) } }
    }
}

@Composable private fun PostCard(post: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 7.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .75f)).padding(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Text("✿", color = Caramel, fontSize = 20.sp); Text("  Сообщество Скатерти", color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        Spacer(Modifier.height(8.dp)); Text(post, color = Ink, fontSize = 15.sp); Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.FavoriteBorder, null, tint = Caramel, modifier = Modifier.size(17.dp)); Text("  Нравится", color = Ink.copy(alpha = .6f), fontSize = 12.sp); Spacer(Modifier.width(20.dp)); Icon(Icons.Default.ChatBubbleOutline, null, tint = Caramel, modifier = Modifier.size(17.dp)); Text("  Комментировать", color = Ink.copy(alpha = .6f), fontSize = 12.sp) }
    }
}

@Composable private fun ProfileScreen(s: AppState, vm: KitchenViewModel) {
    Column(Modifier.fillMaxSize()) {
        Header("Ваше место за столом", "Профиль")
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(90.dp).clip(RoundedCornerShape(45.dp)).background(Blue), contentAlignment = Alignment.Center) { Text("✿", fontSize = 42.sp, color = Color.White) }
            Spacer(Modifier.height(12.dp)); Text("Гость Скатерти", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text("@guest · Домашний кулинар", color = Ink.copy(alpha = .65f))
            Spacer(Modifier.height(20.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { Stat("Рецепты", s.recipes.count { it.author == "Вы" }.toString()); Stat("Подписчики", "0"); Stat("Подписки", "0") }
            Spacer(Modifier.height(20.dp)); OutlinedButton(onClick = { vm.notice("Авторизация будет доступна после настройки Supabase") }, modifier = Modifier.fillMaxWidth()) { Text("Войти или зарегистрироваться") }
            Spacer(Modifier.height(20.dp)); Text("Избранное", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        }
        LazyColumn(Modifier.weight(1f)) { items(s.recipes.filter { it.saved }) { RecipeRow(it, vm) } }
    }
}
@Composable private fun Stat(label: String, value: String) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(value, color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text(label, color = Ink.copy(alpha = .6f), fontSize = 12.sp) } }

@Composable private fun BottomBar(selected: Int, vm: KitchenViewModel) {
    NavigationBar(containerColor = Color.White, tonalElevation = 5.dp) {
        val items = listOf(Triple("Главная", Icons.Default.Home, 0), Triple("Рецепты", Icons.Default.MenuBook, 1), Triple("Создать", Icons.Default.AddCircle, 2), Triple("Общение", Icons.Default.Forum, 3), Triple("Профиль", Icons.Default.Person, 4))
        items.forEach { (label, icon, index) -> NavigationBarItem(selected == index, onClick = { vm.tab(index) }, icon = { Icon(icon, contentDescription = label) },
            label = { Text(label, fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Caramel, selectedTextColor = Navy, indicatorColor = Cream)) }
    }
}
