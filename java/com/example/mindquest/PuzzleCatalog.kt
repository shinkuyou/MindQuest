package com.example.mindquest

internal class PuzzleCatalog(private val english: Boolean) {
    private fun entry(ru: Puzzle, en: Puzzle, sameAnswer: Boolean = true): Puzzle {
        val current = if (english) en else ru
        val other = if (english) ru else en
        return if (sameAnswer) Puzzle(current.text, (current.answers + other.answers).distinct(), current.hint) else current
    }

    val riddles = listOf(
        entry(
            p("Я есть у каждого человека, но никто не может меня увидеть. Что это?", "Это рождается у вас в голове", "мысль", "мысли", "разум", "ум", "душа"),
            p("Everyone has one. It can cross your mind, but no one can see it. What is it?", "It begins in your head.", "thought", "idea", "mind")
        ),
        entry(
            p("Что можно увидеть с закрытыми глазами?", "Это бывает ночью", "сон", "сны", "сновидение"),
            p("What can you see with your eyes closed while you sleep?", "Think of a story that unfolds at night.", "dream", "dreams")
        ),
        entry(
            p("Чем больше из неё берёшь, тем больше она становится. Что это?", "Её копают лопатой", "яма", "ямка"),
            p("The more earth you take out of me, the bigger I get. What am I?", "You can make one with a shovel.", "hole", "pit")
        ),
        entry(
            p("Что принадлежит тебе, но другие используют это чаще, чем ты?", "Тебя так зовут", "имя"),
            p("What belongs to you, but other people say it more often than you do?", "You usually hear it when someone calls you.", "name", "your name")
        ),
        entry(
            p("Не лает, не кусает, а в дом не пускает.", "Висит на двери", "замок"),
            p("I have no teeth to bite with and no voice to bark with, yet I can keep you out of a house. What am I?", "Look at the door.", "lock", "padlock")
        ),
        entry(
            p("Висит груша — нельзя скушать.", "Она светится", "лампочка", "лампа"),
            p("I hang from the ceiling like a pear and glow when you flip a switch. What am I?", "I turn electricity into light.", "light bulb", "bulb", "lightbulb", "lamp")
        ),
        entry(
            p("Зимой и летом одним цветом.", "Её наряжают на Новый год", "ёлка", "ель", "елка"),
            p("My needles stay green through summer and winter. Which tree am I?", "People decorate me in December.", "fir", "fir tree", "spruce", "christmas tree", "evergreen")
        ),
        entry(
            p("Сидит дед, во сто шуб одет. Кто его раздевает, тот слёзы проливает.", "Овощ, от которого плачут", "лук"),
            p("Peel off my many coats and tears run down your cheeks. What am I?", "You might chop me for soup.", "onion")
        ),
        entry(
            p("Без окон, без дверей — полна горница людей.", "Зелёный овощ с семечками", "огурец"),
            p("My green house has no doors or windows, but it is full of little seeds. What am I?", "I can become a pickle.", "cucumber")
        ),
        entry(
            p("Что идёт, не двигаясь с места?", "Его измеряют часами", "время"),
            p("What passes even when the clock stands still?", "Clocks measure it.", "time")
        ),
        entry(
            p("У него есть зубы, но он никогда не кусается. Что это?", "Им причёсываются", "расчёска", "расческа", "гребень", "гребешок"),
            p("I have teeth but never bite. You draw me through your hair. What am I?", "Look beside the hairbrush.", "comb")
        ),
        entry(
            p("У неё есть горлышко, но нет головы. Что это?", "В неё наливают воду", "бутылка"),
            p("What has a neck but no head and holds a drink?", "It may have a cork.", "bottle")
        ),
        entry(
            p("Летит — молчит, лежит — молчит, когда умрёт, тогда заревёт.", "Весной он тает и превращается в ручьи", "снег"),
            p("I fall silently and lie quietly. In spring I turn into noisy streams. What am I?", "A cold, white blanket.", "snow")
        ),
        entry(
            p("Без рук, без ног, а ворота открывает.", "Его не видно, но он дует", "ветер"),
            p("I have no hands, yet I can swing an unlatched gate open. What am I?", "You can feel me blowing.", "wind")
        ),
        entry(
            p("Красна девица сидит в темнице, а коса на улице.", "Оранжевый овощ, растёт в земле", "морковь", "морковка"),
            p("My orange root hides underground while my green top waves above. What am I?", "Think of a crunchy root vegetable.", "carrot")
        ),
        entry(
            p("Течёт, течёт — не вытечет, бежит, бежит — не выбежит.", "У неё есть берега", "река", "речка"),
            p("I run all day between two banks. What am I?", "My water flows downstream.", "river", "stream")
        ),
        entry(
            p("Кто приходит, кто уходит — все её за ручку водят.", "Её открывают и закрывают", "дверь"),
            p("Everyone who comes or goes takes me by the handle. What am I?", "I swing on hinges.", "door")
        ),
        entry(
            p("Два кольца, два конца, а посередине гвоздик.", "Ими режут бумагу", "ножницы"),
            p("Two loops and two blades meet at a pivot. What are they?", "Use them to cut paper.", "scissors", "a pair of scissors")
        ),
        entry(
            p("Что можно приготовить, но нельзя съесть?", "Это задают в школе", "уроки", "урок", "домашнее задание", "домашку"),
            p("What might a pupil prepare at home but never eat?", "A teacher checks it.", "homework", "lesson", "lessons")
        ),
        entry(
            p("Его бросают, когда он нужен, и поднимают, когда он не нужен.", "Это есть у корабля", "якорь"),
            p("A sailor drops me when I am needed and raises me when I am not. What am I?", "I hold a ship in place.", "anchor")
        ),
        entry(
            p("Что всегда идёт, но никогда не приходит?", "Оно после сегодня", "завтра", "будущее"),
            p("What is always on its way, but becomes today as soon as it arrives?", "Look one day ahead.", "tomorrow")
        ),
        entry(
            p("Вечером на землю слетает, ночь на земле пребывает, утром опять улетает.", "Капли на траве утром", "роса"),
            p("What forms overnight as tiny drops on the grass, then disappears in the sun?", "The air cools and water condenses.", "dew")
        ),
        entry(
            p("Не огонь, а жжётся.", "Растение у забора", "крапива"),
            p("What green plant can sting your skin without a flame?", "Its leaves have tiny stinging hairs.", "nettle", "stinging nettle")
        ),
        entry(
            p("Сто одёжек — и все без застёжек.", "Из неё делают щи", "капуста"),
            p("A hundred leafy coats and not a single fastening. What vegetable is this?", "A head of it can make coleslaw.", "cabbage")
        ),
        entry(
            p("Его можно услышать, но нельзя увидеть, и оно всегда повторяет за тобой.", "Живёт в горах и пещерах", "эхо"),
            p("What repeats your call in a canyon but has no voice of its own?", "Sound bounces off the rock.", "echo")
        ),
        entry(
            p("Меня кладут между страницами, и завтра я помню, где вы остановились. Что я?", "Искать меня нужно внутри книги.", "закладка"),
            p("I sleep between pages and remember where you stopped reading. What am I?", "Look inside a book.", "bookmark")
        ),
        entry(
            p("Какой карманный инструмент указывает на север, даже когда не видно солнца?", "Его стрелка реагирует на магнитное поле Земли.", "компас"),
            p("What pocket instrument points north even when the sun is hidden?", "Its needle responds to Earth’s magnetic field.", "compass")
        ),
        entry(
            p("У меня одно ушко, в которое продевают нитку. Что я?", "Я ныряю в ткань острым концом.", "игла", "иголка"),
            p("I have one eye for a thread and dive through cloth headfirst. What am I?", "A tailor keeps me close.", "needle", "sewing needle")
        ),
        entry(
            p("На мне целый город, но все улицы помещаются на листе. Что я?", "Со мной проще найти дорогу.", "карта", "план города"),
            p("A whole city fits on my sheet of paper. What am I?", "Use me to find a street.", "map", "city map")
        ),
        entry(
            p("Я стою на месте, пока солнце движется, а моя тень показывает час. Что я?", "Ищите циферблат под открытым небом.", "солнечные часы"),
            p("I stand still as the sun moves, yet my shadow tells the time. What am I?", "Look for a dial outdoors.", "sundial")
        ),
        entry(
            p("Две стеклянные колбы, узкая шейка, а минуты пересыпаются крупинками. Что это?", "Чтобы начать снова, переверните меня.", "песочные часы"),
            p("Two glass bulbs share a narrow neck, and minutes fall grain by grain. What am I?", "Turn me over to start again.", "hourglass", "sand timer")
        ),
        entry(
            p("Какой след остаётся за самолётом, хотя в небе нет дороги?", "В холодном воздухе за двигателями образуются кристаллы льда.", "инверсионный след", "конденсационный след", "белый след", "след"),
            p("What white trail can a jet leave across a clear blue sky?", "Ice crystals form behind the engines.", "contrail", "condensation trail", "vapour trail", "vapor trail")
        ),
        entry(
            p("Я показываю ваше лицо и поднимаю руку в тот же миг, что и вы. Что я?", "Моя поверхность отражает свет.", "зеркало"),
            p("I show your face and raise a hand the instant you do. What am I?", "My surface reflects light.", "mirror")
        ),
        entry(
            p("Меня точат, и от этого я становлюсь короче. Чем я оставляю графитовый след?", "У меня деревянная рубашка.", "карандаш"),
            p("Sharpen me and I get shorter. What leaves this graphite trail?", "I wear a wooden coat.", "pencil")
        ),
        entry(
            p("Какой прибор отсчитывает ровные удары, помогая пианисту держать темп?", "Его маятник качается в такт.", "метроном"),
            p("What device ticks at steady intervals to help a pianist keep time?", "Its pendulum swings to the beat.", "metronome")
        ),
        entry(
            p("Внутри у меня пружина и лента с делениями. Потянешь за край — измерю комнату. Что я?", "Лента сматывается обратно в корпус.", "рулетка", "измерительная рулетка"),
            p("Inside me is a spring and a marked strip. Pull my end to measure a room. What am I?", "My strip rolls back into its case.", "tape measure", "measuring tape")
        ),
        entry(
            p("Я превращаю далёкую звезду в объект наблюдения с помощью линз или зеркал. Что я?", "Астроном направляет меня в небо.", "телескоп"),
            p("I gather light with lenses or mirrors so you can study a distant star. What am I?", "An astronomer points me at the sky.", "telescope")
        ),
        entry(
            p("Я застываю у края крыши и расту остриём вниз. Что я?", "Меня создают капли талой воды и мороз.", "сосулька"),
            p("I freeze on the edge of a roof and grow point first towards the ground. What am I?", "Dripping water meets a cold night.", "icicle")
        ),
        entry(
            p("На сцене я прячу актёров до начала спектакля, а потом раздвигаюсь. Что я?", "Меня вешают перед сценой.", "занавес", "занавеска", "театральный занавес"),
            p("I hide the actors before the play, then part to reveal them. What am I?", "I hang across the stage.", "curtain", "stage curtain")
        ),
        entry(
            p("Я крепко держусь за железо без клея, а на холодильнике удерживаю записку. Что я?", "У меня два полюса.", "магнит", "магнитик"),
            p("I cling to iron without glue and can hold a note on a fridge. What am I?", "I have two poles.", "magnet", "fridge magnet")
        ),
        entry(
            p("Меня раздвигают над головой в дождь и складывают в прихожей. Что я?", "У меня ручка, спицы и купол.", "зонт", "зонтик"),
            p("Open me above your head in the rain and fold me in the hallway. What am I?", "I have a handle, ribs and a canopy.", "umbrella")
        ),
        entry(
            p("В меня дуют, чтобы подать сигнал. Пальцы на отверстиях мне не нужны, а звук получается резкий. Что я?", "Меня носит футбольный судья.", "свисток"),
            p("Blow into me and I give a sharp signal without any finger holes. What am I?", "A referee carries me.", "whistle")
        ),
        entry(
            p("Как называется прозрачное увеличительное стекло с ручкой?", "Через меня виднее мелкий шрифт.", "лупа", "увеличительное стекло"),
            p("What handheld lens makes tiny print appear larger?", "A detective might carry one.", "magnifying glass", "magnifier", "hand lens")
        ),
    )

    val logic = listOf(
        entry(
            p("В вазе лежат три яблока. Вы взяли два. Сколько яблок у вас в руках?", "Сколько вы забрали себе?", "2"),
            p("There are three apples in a bowl. You take two. How many did you take?", "Count the apples in your hands.", "2")
        ),
        entry(
            p("Сколько месяцев в году имеют 28 дней?", "28 дней есть в каждом месяце", "12", "все"),
            p("How many months of the year have at least 28 days?", "Even the shortest month qualifies.", "12", "all", "twelve")
        ),
        entry(
            p("У отца Маши 4 дочери: Ляля, Лёля, Лиля. Как зовут четвёртую?", "Перечитайте начало", "маша"),
            p("Masha’s father has four daughters. Three are Lyalya, Lyolya and Lilya. Who is the fourth?", "Read the beginning again.", "Masha")
        ),
        entry(
            p("Что тяжелее: килограмм ваты или килограмм железа?", "Сравните числа", "одинаково", "поровну", "одинаковы", "равны", "ничего"),
            p("Which weighs more, a kilogram of cotton or a kilogram of iron?", "Compare the two masses.", "neither", "equal", "the same", "same", "both weigh the same")
        ),
        entry(
            p("Вы обогнали бегуна, бежавшего вторым. Каким вы теперь бежите?", "Вы заняли его место", "2", "второй", "вторым"),
            p("You overtake the runner in second place. What place are you in now?", "You take that runner’s position.", "2", "second", "2nd")
        ),
        entry(
            p("У мамы Миши трое детей: Апрель, Май и … Как зовут третьего?", "Перечитайте вопрос", "миша"),
            p("Misha’s mother has three children. Two are called April and May. What is the third child called?", "Read the first two words.", "Misha")
        ),
        entry(
            p("Самолёт разбился ровно на границе двух стран. Где похоронят выживших?", "Выжившие живы", "нигде", "выживших не хоронят", "их не хоронят", "никого"),
            p("A plane crashes on a border. Where do they bury the survivors?", "Think about the word “survivors”.", "nowhere", "they are alive", "you do not bury survivors")
        ),
        entry(
            p("Кирпич весит 1 кг и ещё полкирпича. Сколько килограммов весит кирпич?", "Половина кирпича — 1 кг", "2"),
            p("A brick weighs one kilogram plus half a brick. How many kilograms does it weigh?", "One half of the brick weighs one kilogram.", "2")
        ),
        entry(
            p("У каждого из трёх братьев есть одна сестра. Сколько всего детей в семье?", "Сестра у них общая", "4"),
            p("Three brothers share one sister. How many children are there altogether?", "Count the sister only once.", "4")
        ),
        entry(
            p("Бревно распилили на 5 частей. Сколько было сделано распилов?", "Распилов на один меньше частей", "4"),
            p("A single log is sawn into five pieces, one cut at a time. How many cuts are needed?", "Start with one piece.", "4")
        ),
        entry(
            p("Аня выше Бори, а Боря выше Вовы. Кто самый низкий?", "Расставьте по росту", "вова"),
            p("Anya is taller than Borya, and Borya is taller than Vova. Who is shortest?", "Arrange the three by height.", "Vova")
        ),
        entry(
            p("Продолжите ряд букв: О, Д, Т, Ч, П, Ш, С, …", "Один, два, три…", "в"),
            p("Complete the initials of the English counting numbers: O, T, T, F, F, S, S, …", "Say one, two, three and keep going.", "E"), sameAnswer = false
        ),
        entry(
            p("Оля пришла раньше Иры, но позже Лены. Кто пришёл первой?", "Запишите имена по времени прихода.", "лена"),
            p("Olya arrived before Ira but after Lena. Who arrived first?", "List the names in arrival order.", "Lena")
        ),
        entry(
            p("В ящике только синие и красные носки. Сколько нужно взять вслепую, чтобы точно нашлись два одного цвета?", "Первые два могут быть разного цвета.", "3"),
            p("A drawer holds only red and blue socks. How many must you draw blind to guarantee a matching colour pair?", "The first two might be different colours.", "3")
        ),
        entry(
            p("Четыре человека пожали друг другу руки по одному разу. Сколько было рукопожатий?", "Для первого человека есть три партнёра, для следующего — два новых.", "6"),
            p("Four people each shake hands with everyone else once. How many handshakes take place?", "Count three new partners, then two, then one.", "6")
        ),
        entry(
            p("Сегодня четверг. Какой день недели будет через 17 дней?", "Две полные недели вернут вас в четверг.", "воскресенье"),
            p("Today is Thursday. What day is it in 17 days?", "Two full weeks take you back to Thursday.", "Sunday")
        ),
        entry(
            p("В очереди за Ниной стоят четверо, а перед ней — трое. Сколько человек в очереди?", "Учтите саму Нину.", "8"),
            p("Four people stand behind Nina in a queue and three stand ahead. How many are in the queue?", "Include Nina herself.", "8")
        ),
        entry(
            p("Лифт поднялся с третьего этажа на семь этажей, затем спустился на четыре. Где он остановился? Ответьте числом.", "Сначала найдите этаж после подъёма.", "6"),
            p("A lift goes up seven floors from floor 3, then down four. On which numbered floor does it stop?", "Find the floor after the upward trip first.", "6")
        ),
        entry(
            p("На столе три красные фишки и одна белая. Сколько фишек нужно перевернуть белой стороной вверх, чтобы красных и белых стало поровну, если обратная сторона каждой красной фишки белая?", "Каждый переворот уменьшает одно количество и увеличивает другое.", "1"),
            p("Three red counters and one white counter are visible. Each red counter is white underneath. How many red counters must you flip to show equal numbers of both colours?", "One flip changes both counts.", "1")
        ),
        entry(
            p("Если завтра будет пятница, какой день был вчера?", "Сначала определите сегодняшний день.", "среда", "в среду"),
            p("If tomorrow is Friday, what day was yesterday?", "Work out what day today is first.", "Wednesday")
        ),
        entry(
            p("Два отца и два сына купили три билета, по одному каждому. Сколько поколений в этой семье?", "Один человек одновременно отец и сын.", "3"),
            p("Two fathers and two sons buy three tickets, one per person. How many generations are there?", "One person is both a father and a son.", "3")
        ),
        entry(
            p("На круглой дорожке стоят 8 фонарей с равными промежутками. Сколько промежутков вы пройдёте за полный круг?", "Последний фонарь тоже соединён с первым.", "8"),
            p("Eight lamps are evenly spaced around a circular path. How many gaps do you pass in a full lap?", "The last lamp also connects back to the first.", "8")
        ),
        entry(
            p("Из букв «кот» составьте другое слово, обозначающее движение электрического заряда.", "Переставьте первую и последнюю буквы.", "ток"),
            p("Unscramble ENTRCUR to name the flow of electric charge.", "It can be measured in amperes.", "current")
        ),
        entry(
            p("У Лены ключ длиннее синего, но короче красного. Какой из трёх ключей самый длинный?", "Составьте цепочку из трёх ключей.", "красный", "красный ключ"),
            p("Lena’s key is longer than the blue key but shorter than the red key. Which key is longest?", "Put the three keys in length order.", "red", "red key")
        ),
        entry(
            p("Выберите лишнее слово по числу слогов: дом, кот, сыр, луна.", "Произнесите слова медленно.", "луна"),
            p("Which word has a different number of syllables: house, cat, cheese, planet?", "Say each word slowly.", "planet"), sameAnswer = false
        ),
        entry(
            p("Пять книг стоят на полке. Между первой и последней сколько книг?", "Уберите из счёта обе крайние книги.", "3"),
            p("Five books stand in a row. How many are between the first and the last?", "Leave out both end books.", "3")
        ),
        entry(
            p("У двух кубиков по шесть граней. Их склеили по одной грани. Сколько исходных граней осталось снаружи?", "Две грани скрыты в месте склейки.", "10"),
            p("Two six-faced cubes are glued together face to face. How many original faces remain exposed?", "Two faces are hidden at the join.", "10")
        ),
        entry(
            p("На табличке пароль из трёх цифр. Первая — 4, каждая следующая на 2 больше предыдущей. Какой пароль?", "Читайте цифры слева направо.", "468"),
            p("A three-digit code starts with 4. Each following digit is 2 greater than the previous one. What is the code?", "Read the digits from left to right.", "468")
        ),
        entry(
            p("Год невисокосный. Сколько дней пройдёт от полудня 28 февраля до полудня 2 марта?", "Сразу после 28 февраля наступит 1 марта.", "2"),
            p("In a non-leap year, how many days elapse from noon on 28 February to noon on 2 March?", "The day after 28 February is 1 March.", "2")
        ),
        entry(
            p("Только один из трёх конвертов пуст. Красный и синий содержат письма. Какого цвета пустой конверт, если третий — зелёный?", "Исключите конверты с письмами.", "зелёный", "зеленый"),
            p("Exactly one of three envelopes is empty. The red and blue ones hold letters, and the third is green. Which colour is empty?", "Cross out the two with letters.", "green")
        ),
    )

    val math = listOf(
        entry(
            p("Какое наименьшее положительное целое число делится на все числа от 1 до 10?", "Это НОК чисел 1…10", "2520"),
            p("What is the smallest positive integer divisible by every integer from 1 to 10?", "Find the least common multiple.", "2520")
        ),
        entry(
            p("Сколько будет 2 + 2 × 2?", "Сначала умножение", "6"),
            p("What is 2 + 2 × 2?", "Multiply first.", "6")
        ),
        entry(
            p("Сколько будет половина от половины от 100?", "100 → 50 → ?", "25"),
            p("What is half of half of 100?", "Halve 100, then halve the result.", "25")
        ),
        entry(
            p("Сыну 10 лет, отец в 4 раза старше. Через сколько лет отец будет старше сына ровно вдвое?", "40 + x = 2 × (10 + x)", "20"),
            p("A boy is 10 and his father is four times his age. In how many years will his father be twice his age?", "Solve 40 + x = 2 × (10 + x).", "20")
        ),
        entry(
            p("Мяч и бита вместе стоят 110 ₽. Бита дороже мяча на 100 ₽. Сколько рублей стоит мяч?", "Не 10!", "5"),
            p("A ball and a bat cost 110 rubles together. The bat costs 100 rubles more. How many rubles does the ball cost?", "Remove the difference, then split the rest in half.", "5")
        ),
        entry(
            p("Чему равна сумма всех чисел от 1 до 100?", "Складывайте пары 1+100, 2+99…", "5050"),
            p("What is the sum of the integers from 1 to 100?", "Pair 1 with 100, 2 with 99 and so on.", "5050")
        ),
        entry(
            p("Сколько будет 15% от 200?", "10% — это 20", "30"),
            p("What is 15% of 200?", "Find 10% and 5% separately.", "30")
        ),
        entry(
            p("Сколько градусов составляет сумма углов треугольника?", "Это половина полного оборота", "180"),
            p("How many degrees do the interior angles of a triangle add up to?", "Think of a half turn.", "180")
        ),
        entry(
            p("3 курицы за 3 дня сносят 3 яйца. Сколько яиц снесут 6 куриц за 6 дней?", "Одна курица — одно яйцо за 3 дня", "12"),
            p("Three hens lay three eggs in three days. At that rate, how many eggs do six hens lay in six days?", "Each hen lays one egg every three days.", "12")
        ),
        entry(
            p("Запишите десятичной дробью: 1/2 + 1/4", "0,5 + 0,25", "0.75"),
            p("Write 1/2 + 1/4 as a decimal.", "Add 0.5 and 0.25.", "0.75")
        ),
        entry(
            p("Найдите x: 3x + 7 = 22", "Перенесите 7 вправо", "5"),
            p("Solve for x: 3x + 7 = 22.", "Subtract 7 from both sides.", "5")
        ),
        entry(
            p("Периметр квадрата 36 см. Чему равна его площадь (в см²)?", "Сторона = 36 ÷ 4", "81"),
            p("A square has a perimeter of 36 cm. What is its area in square centimetres?", "Divide 36 by 4 to get the side length.", "81")
        ),
        entry(
            p("Стороны прямоугольника 6 и 8. Чему равна его диагональ?", "Теорема Пифагора", "10"),
            p("A rectangle has sides of 6 and 8. How long is its diagonal?", "Use the Pythagorean theorem.", "10")
        ),
        entry(
            p("Поезд едет со скоростью 60 км/ч. Сколько километров он проедет за 2,5 часа?", "Скорость × время", "150"),
            p("A train travels at 60 km/h. How many kilometres does it cover in 2.5 hours?", "Multiply speed by time.", "150")
        ),
        entry(
            p("В рецепте на 4 порции нужно 180 г риса. Сколько граммов понадобится на 6 порций?", "Сначала посчитайте рис на одну порцию.", "270"),
            p("A recipe for four servings needs 180 g of rice. How many grams do six servings need?", "Find the amount per serving first.", "270")
        ),
        entry(
            p("Цена тетради снизилась с 80 до 68 рублей. На сколько процентов снизилась цена?", "Разделите скидку на первоначальную цену.", "15"),
            p("A notebook drops in price from 80 to 68 rubles. What is the percentage decrease?", "Divide the discount by the original price.", "15")
        ),
        entry(
            p("Длина прямоугольника 9 см, ширина 4 см. Найдите периметр в сантиметрах.", "Сложите длину и ширину, затем удвойте.", "26"),
            p("A rectangle is 9 cm long and 4 cm wide. What is its perimeter in centimetres?", "Add the two different sides and double.", "26")
        ),
        entry(
            p("Среднее арифметическое чисел 8, 13 и x равно 12. Найдите x.", "Сумма трёх чисел равна 36.", "15"),
            p("The mean of 8, 13 and x is 12. What is x?", "The three numbers total 36.", "15")
        ),
        entry(
            p("Сколько минут в 2,75 часа?", "Разделите время на целые часы и три четверти часа.", "165"),
            p("How many minutes are in 2.75 hours?", "Split it into two hours and three quarters of an hour.", "165")
        ),
        entry(
            p("В коробке 24 карандаша. Три восьмых из них зелёные. Сколько зелёных карандашей?", "Найдите одну восьмую и умножьте на три.", "9"),
            p("A box holds 24 pencils. Three eighths are green. How many pencils are green?", "Find one eighth and multiply by three.", "9")
        ),
        entry(
            p("Цена товара 500 рублей. Сначала её повысили на 10%, затем снизили на 10%. Какова итоговая цена в рублях?", "Вторая скидка считается от новой цены.", "495"),
            p("An item costs 500 rubles. Its price rises by 10% and then falls by 10%. What is the final price in rubles?", "The discount uses the increased price.", "495")
        ),
        entry(
            p("Сколько разных двузначных чисел можно составить из цифр 1, 2, 3 без повторений?", "Для десятков есть три выбора, для единиц остаётся два.", "6"),
            p("How many different two-digit numbers can be made from 1, 2 and 3 without repeating a digit?", "There are three choices for the first digit and two for the second.", "6")
        ),
        entry(
            p("Сколько литров воды в полном прямоугольном аквариуме размером 40 × 25 × 20 см?", "В одном литре 1000 кубических сантиметров.", "20"),
            p("How many litres fill a rectangular tank measuring 40 × 25 × 20 cm?", "One litre is 1,000 cubic centimetres.", "20")
        ),
        entry(
            p("Поезд прошёл 90 км за 1 час 30 минут. Какова средняя скорость в км/ч?", "Выразите время в часах.", "60"),
            p("A train covers 90 km in 1 hour 30 minutes. What is its average speed in km/h?", "Express the time in hours.", "60")
        ),
        entry(
            p("Сколько целых чисел от 1 до 50 включительно делятся на 7?", "Последнее подходящее число — 49.", "7"),
            p("How many integers from 1 through 50 are divisible by 7?", "The last multiple in range is 49.", "7")
        ),
        entry(
            p("У треугольника два угла равны 48° и 67°. Сколько градусов в третьем угле?", "Из 180 вычтите два известных угла.", "65"),
            p("A triangle has angles of 48° and 67°. How many degrees is the third angle?", "Subtract the two known angles from 180.", "65")
        ),
        entry(
            p("Велосипедист проехал 12 км из маршрута длиной 30 км. Какой процент маршрута он проехал?", "Разделите пройденное расстояние на длину маршрута.", "40"),
            p("A cyclist has covered 12 km of a 30 km route. What percentage is complete?", "Divide distance covered by total distance.", "40")
        ),
        entry(
            p("Найдите положительное число, квадрат которого больше 40 и меньше 50 и которое само является целым.", "Сравните квадраты 6, 7 и 8.", "7"),
            p("Which positive integer has a square greater than 40 and less than 50?", "Compare the squares of 6, 7 and 8.", "7")
        ),
        entry(
            p("Сколько сдачи дадут с 1000 рублей за три билета по 185 рублей?", "Сначала посчитайте стоимость всех билетов.", "445"),
            p("How many rubles in change do you get from 1,000 for three tickets at 185 each?", "Find the total ticket price first.", "445")
        ),
        entry(
            p("Куб с ребром 3 см покрасили снаружи. Какую площадь в квадратных сантиметрах покрыли краской?", "У куба шесть одинаковых квадратных граней.", "54"),
            p("A cube with 3 cm edges is painted on the outside. How many square centimetres are painted?", "A cube has six equal square faces.", "54")
        ),
        entry(
            p("Половина числа плюс его четверть равны 21. Какое это число?", "Три четверти числа равны 21.", "28"),
            p("Half a number plus a quarter of it equals 21. What is the number?", "Three quarters of the number total 21.", "28")
        ),
        entry(
            p("Из 2,4 метра ленты отрезали 85 сантиметров. Сколько сантиметров осталось?", "Переведите метры в сантиметры перед вычитанием.", "155"),
            p("Cut 85 centimetres from a 2.4 metre ribbon. How many centimetres remain?", "Convert metres to centimetres before subtracting.", "155")
        ),
    )

    val special = listOf(
        entry(
            p("У Пети столько же братьев, сколько сестёр, а у его сестры братьев вдвое больше, чем сестёр. Сколько детей в семье?", "Мальчиков на одного больше, чем девочек", "7"),
            p("Peter has as many brothers as sisters. His sister has twice as many brothers as sisters. How many children are there?", "There is one more boy than girl.", "7")
        ),
        entry(
            p("Два поезда в 100 км друг от друга едут навстречу по 50 км/ч. Муха летает между ними со скоростью 75 км/ч до их встречи. Сколько километров она пролетит?", "Поезда встретятся через час", "75"),
            p("Two trains are 100 km apart and approach each other at 50 km/h each. A fly travels between them at 75 km/h until they meet. How far does it fly in kilometres?", "Work out how long the trains take to meet.", "75")
        ),
        entry(
            p("Среди 9 одинаковых монет одна фальшивая (легче). За какое наименьшее число взвешиваний на чашечных весах её точно найти?", "Делите монеты на три кучки", "2"),
            p("One of nine identical-looking coins is lighter. What is the fewest balance-scale weighings that always finds it?", "Divide the coins into three equal piles.", "2")
        ),
        entry(
            p("Сколько всего квадратов (любого размера) на шахматной доске 8×8?", "1² + 2² + … + 8²", "204"),
            p("How many squares of all sizes are there on an 8 × 8 chessboard?", "Add 1² + 2² + … + 8².", "204")
        ),
        entry(
            p("Чему равна сумма углов выпуклого восьмиугольника (в градусах)?", "(n − 2) × 180", "1080"),
            p("What is the sum of the interior angles of a convex octagon, in degrees?", "Use (n − 2) × 180.", "1080")
        ),
        entry(
            p("Кувшинки на озере удваиваются каждый день и покрыли всё озеро за 48 дней. За сколько дней они покрыли половину озера?", "Удвоение за один день", "47"),
            p("Water lilies double their covered area each day and fill a lake on day 48. On what day was it half full?", "Go back one doubling.", "47")
        ),
        entry(
            p("Сколькими нулями оканчивается число 100! (факториал)?", "Считайте множители 5", "24"),
            p("How many trailing zeros does 100! have in base ten?", "Count factors of five, including the extra ones in multiples of 25.", "24")
        ),
        entry(
            p("Чему равна сумма 1 + 3 + 5 + … + 99?", "Сумма первых n нечётных = n²", "2500"),
            p("What is 1 + 3 + 5 + … + 99?", "The first n odd numbers add up to n².", "2500")
        ),
        entry(
            p("Продолжите ряд: 1, 11, 21, 1211, 111221, …", "Читайте предыдущее число вслух", "312211"),
            p("Continue the sequence: 1, 11, 21, 1211, 111221, …", "Describe the digits in the previous term in groups.", "312211")
        ),
        entry(
            p("Сколько раз в сутки часовая и минутная стрелки совпадают?", "Не 24", "22"),
            p("How many times in 24 hours do the hour and minute hands coincide?", "Count coincidences in a 12-hour cycle and double it.", "22")
        ),
        entry(
            p("Какое наименьшее целое число больше 6 при делении на 2, 3, 4, 5 и 6 даёт остаток 1?", "НОК(2…6) + 1", "61"),
            p("What is the smallest integer greater than 6 that leaves remainder 1 when divided by each integer from 2 to 6?", "Add one to the least common multiple.", "61")
        ),
    )
}
