# ExplosiveAPI-GIT
**[English](#english)** | **[Русский](#русский)**
# English
This repository was created for my ExplosiveApi library! Here you can find all the necessary functions for your add‑on.  
The phrase ``G power`` here stands for ``gunpowder power``.  
# About the mod
The mod is a counter of explosive substances. Take vanilla gunpowder, for example.  
By default, its explosiveness is measured in 1 G power:  
<img width="523" height="236" alt="image" src="https://github.com/user-attachments/assets/0727e1b6-2ec6-496d-9fdd-bc20be9e8c47" />  
If you have a stack of gunpowder in your hand, inventory, or chest, the slot will have a total of 64 G of power:  
<img width="530" height="234" alt="image" src="https://github.com/user-attachments/assets/08e8c94b-9de2-4482-b9b9-77c4ea5c620a" />  
# How the counter works
First, during the server-side launch, a graph is built from all the recipes. The explosion hazard starts being calculated from bottom to top.
Items that are not in the configs and do not have a recipe receive 0G; then items with a recipe are considered:
the mod calculates the amount of G power, adds it up, and divides it by the output quantity and the number of recipes.
For example, dynamite. It is crafted from 5 sand and 5 gunpowder -> sand = 0G -> gunpowder = 1G -> dynamite = 5G.  
# What commands are available in the mod
Reload: ``/explosiveAPI reload``  
Info about explosion power in hand: ``/explosiveAPI getInfo``  
# What functions can be used for your add-on
You will only need the GunpowderCounter class.  
Checking for the completion of recipe analysis: ``GunpowderCounter.isCacheLoaded();``  
Obtaining G power from an item: ``GunpowderCounter.getExplosivePower(ItemStack stack);``  
Obtaining a copy of the entire map of explosive items (ResourceLocation, Integer): ``GunpowderCounter.getPowerCache();``  
Recalculating G power: ``GunpowderCounter.recomputeCache(Level level)``  
  
**Don't use the following methods too often!**  
Obtaining the total G power from an item, rounded to the thousandths place (String value): ``GunpowderCounter.getStringExplosivePower(ItemStack stack);``  
Obtaining the total G power from a slot, rounded to the thousandths place (String value): ``GunpowderCounter.getStringTotalExplosivePower(ItemStack stack)``  
# Русский
Этот репозиторий создан для моей библиотеке ExplosiveApi! Здесь вы можете найти все нужные функции для вашего аддона.  
Словосочетание ``G сила`` здесь расшифровывается, как ``gunpowder сила`` (ну типа пороховая сила).  
# О моде
Мод из себя представляет счетчик взрывоопасных веществ. Возьмем, например, ванильный порох.  
По умолчанию его взрывоопасность измеряется в 1 G силу:  
<img width="543" height="235" alt="image" src="https://github.com/user-attachments/assets/c0bcaa01-7c99-4dfa-bc93-ae79c409aad5" />  
Если у вас в руке, инвентаре или сундуке будет стак пороха, то суммарно у слота будет 64 G силы:  
<img width="568" height="234" alt="image" src="https://github.com/user-attachments/assets/b111a7fa-6fe2-4dd5-bc79-2b5faead1ad6" />  
# Как работает счетчик
Сначала во время запуска серверной части строится граф из всех рецептов. Взрывоопасность начинает считаться снизу вверх.
Предметы, которых нет в конфигах, и у которых нет рецепта, получают 0G, потом рассматриваются предметы с рецептом:
мод считает количество G силы, складывает ее и делит на количество на выходе и количество рецептов.
Например, динамит. Он крафтится из 5 песка и 5 пороха -> песок = 0G -> порох = 1G -> динамит = 5G.  
# Какие команды есть в моде
Перезагрузка: ``/explosiveAPI reload``  
Просмотр инфо о взрывоопасности предмета в руке: ``/explosiveAPI getInfo``  
# Какие функции могут использоваться для вашего аддона
Вам понадобится только класс GunpowderCounter.  
Проверка на завершения анализа рецептов: ``GunpowderCounter.isCacheLoaded();``  
Получение G силы из предмета: ``GunpowderCounter.getExplosivePower(ItemStack stack);``  
Получение копии вообще всей карты взрывоопасных вещей(ResourceLocation, Integer): ``GunpowderCounter.getPowerCache();``  
Пересчит G силы: ``GunpowderCounter.recomputeCache(Level level)``  
  
**Не используйте следующие методы слишком часто!**  
Получение округленного до тысячных G силы из предмета типа String: ``GunpowderCounter.getStringExplosivePower(ItemStack stack);``  
Получение округленного до тысячных G силы из слота типа String: ``GunpowderCounter.getStringTotalExplosivePower(ItemStack stack)``  
