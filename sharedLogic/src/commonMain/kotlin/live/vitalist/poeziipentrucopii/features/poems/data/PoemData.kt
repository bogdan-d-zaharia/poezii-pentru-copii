package live.vitalist.poeziipentrucopii.features.poems.data

import live.vitalist.poeziipentrucopii.features.poems.domain.PoemContent
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemHeader
import live.vitalist.poeziipentrucopii.features.poems.domain.Section

data class PoemEntry(
    val header: PoemHeader,
    val content: PoemContent,
)

val defaultPoems: Map<String, PoemEntry> = mapOf(
  "iarna" to PoemEntry(
    header = PoemHeader(
      poemId = "iarna",
      title = "Iarna",
      image = PoemImages.CHILDREN_IN_WINTER_COATS,
    ),
    content = PoemContent(
      poem = """Totu-i alb în jur cât vezi,
Noi podoabe pomii-ncarcă
Și vibrează sub zăpezi
Satele-adormite parcă.

Doamna Iarnă-n goană trece
În călești de vijelii,
Se turtesc pe geamul rece
Nasuri cârne și hazlii.

Din zăpada albă, moale
Facem omul de zăpadă
Și ghețușul ne îmbie:
- Hai, copii, e iarnă-afară!""",
    ),
  ),
  "am_o_veste_minunata" to PoemEntry(
    header = PoemHeader(
      poemId = "am_o_veste_minunata",
      title = "Am o veste minunată",
      image = PoemImages.TOY_SANTA_WITH_GIFT,
    ),
    content = PoemContent(
      poem = """Am o veste minunată,
O să v-anunț îndată,
Împreună să-așteptăm,
Bun venit să îi urăm
Moșului care străbate
Drumul lung cu traista-n spate,
Să aducă jucării
Pentru voi, iubiți copii.""",
    ),
  ),
  "gazduta_de_nu_ne_crezi" to PoemEntry(
    header = PoemHeader(
      poemId = "gazduta_de_nu_ne_crezi",
      title = "Găzduță, de nu ne crezi",
      image = PoemImages.FAIRY_TALE_WINTER_HOUSE,
    ),
    content = PoemContent(
      poem = """Găzduță, de nu ne crezi,
Ieși afară de ne vezi!
Nu ieși cu mâna goală,
Ci cu covrigei în poală!""",
    ),
  ),
  "iepurasul" to PoemEntry(
    header = PoemHeader(
      poemId = "iepurasul",
      title = "Iepurașul",
      image = PoemImages.CHEERFUL_GRAY_RABBIT,
    ),
    content = PoemContent(
      poem = """- Bine v-am găsit, copii!
Am o veste să vă spun:
L-am adus pe Moș Crăciun
Și-are multe jucării.

Moșul mergea pe cărare
Și-am văzut că-i este greu
Prin zăpada asta mare,
Ca să ducă sacul său.

Eu atunci gândii așa:
Să-l aduc cu sania.
Moș Crăciun mi-a mulțumit
Și morcovi mi-a dăruit.""",
    ),
  ),
  "iedul_cel_mic" to PoemEntry(
    header = PoemHeader(
      poemId = "iedul_cel_mic",
      title = "Iedul cel mic",
      image = PoemImages.YOUNG_SPOTTED_GOAT,
    ),
    content = PoemContent(
      poem = """Eu sunt cel ce-a ascultat
Și-n cuptor m-am furișat,
Iar pe lup eu l-am trișat.

Când mama a venit,
Iute-n brațe i-am sărit
Și pe dat' i-am povestit
Cum lupul ne-a păcălit.""",
    ),
  ),
  "mama_mea" to PoemEntry(
    header = PoemHeader(
      poemId = "mama_mea",
      title = "Mama mea",
      image = PoemImages.MOTHER_HOLDING_BABY,
    ),
    content = PoemContent(
      poem = """Sub fereastra casei mele
Vin și trec atâția pași,
Dar eu știu când trece mama,
Mersul ei e mai gingaș.

Glasul ei răsună dulce,
Eu un cântec îl socot,
Când mă strânge mama-n brațe,
Eu mă fac micuț de tot.

Cerul e senin, dar parcă-i
Floare de nu-mă-uita,
Primăvara-i mai gingașă
Când zâmbești, mama mea.""",
    ),
  ),
  "mai_invatat_ca_sa_cant" to PoemEntry(
    header = PoemHeader(
      poemId = "mai_invatat_ca_sa_cant",
      title = "M-ai învățat ca să cânt",
      image = PoemImages.GIRL_PLAYING_GUITAR,
    ),
    content = PoemContent(
      poem = """M-ai învățat ca să cânt
Ce-i mai frumos pe pământ.
M-ai învățat să doinesc
Tot ce-i bun și omenesc.""",
    ),
  ),
  "sfatul_tau_mama" to PoemEntry(
    header = PoemHeader(
      poemId = "sfatul_tau_mama",
      title = "Sfatul tău, mamă",
      image = PoemImages.MOTHER_DAY_PORTRAIT,
    ),
    content = PoemContent(
      poem = """Sfatul tău, mamă, l-ascult,
Niciodată n-am să-l uit.
Iar ca semn de prețuire,
În cânt ți-aduc mulțumire.""",
    ),
  ),
  "invatatoarea" to PoemEntry(
    header = PoemHeader(
      poemId = "invatatoarea",
      title = "Învățătoarea",
      image = PoemImages.CALM_TEACHER_IN_CLASSROOM,
    ),
    content = PoemContent(
      poem = """În mâini abecedarul cin' ne-a pus,
Creionul între degete stângace?
Și semn cu semn, cu trudă ne-a-nvățat
Să scriem: fericire, pâine, pace.

Vă văd prin ani, din ziua când
Vă aplecați pe-o coală albă
Și-nlănțuiți ca într-o salbă
Cârlige, bețe, buclele în rând.

Cum ne-ntăreați părerea cu un gest
Când la problemă dibuiam nesiguri
Și ne-ntrebați apoi: „Cum ați făcut?”
Încât credeam c-am rezolvat-o singuri.

Și-n drumu-acesta, plin de soare,
Apare-un chip senin precum o zână,
Ce-ți puse prima carte-n mână,
Al dragei noastre-nvățătoare.""",
    ),
  ),
  "mos_craciun" to PoemEntry(
    header = PoemHeader(
      poemId = "mos_craciun",
      title = "Moș Crăciun",
      image = PoemImages.SANTA_VISITING_CHILD,
    ),
    content = PoemContent(
      poem = """Moș Crăciune, Moș Crăciune,
Sfântul nostru bun și drag,
Vei veni și-n noaptea asta
Să ne bați în geam și-n prag?

Vei veni și-n noaptea asta
La copiii toți pe rând,
Moș Crăciun cu barbă albă
Și cu zâmbetul tău blând.""",
    ),
  ),
  "omul_de_zapada" to PoemEntry(
    header = PoemHeader(
      poemId = "omul_de_zapada",
      title = "Omul de zăpadă",
      image = PoemImages.SNOWBALL_FIGHT_WITH_SNOWMAN,
    ),
    content = PoemContent(
      poem = """Hei, omule de zăpadă,
Joacă-te cu noi pe stradă!
Dacă alergi după copii,
Ei fac tumbe, sunt zglobii.

Însă nouă ne e-un frig cumplit!
Năsucul s-a înroșit,
Cineva a și tușit...
- Dar bine, om de zăpadă,
Nu mai sta mereu afară!
Vino să te încălzești,
Nu vrem să te îmbolnăvești!

- Copii, de mă încălzesc
La sobă, mă și topesc,
Că doar unde trăiesc
E un ținut înghețat
Și de oameni neumblat.""",
    ),
  ),
  "iarna_pe_ulita" to PoemEntry(
    header = PoemHeader(
      poemId = "iarna_pe_ulita",
      title = "Iarna pe uliță",
      author = "George Coșbuc",
      image = PoemImages.CHILDREN_SKIING,
    ),
    content = PoemContent(
      poem = """A-nceput de ieri să cadă
Câte-un fulg, acum a stat,
Norii s-au mai răzbunat
Spre apus, dar stau grămadă
Peste sat.

Nu e soare, dar e bine,
Și pe râu e numai fum.
Vântu-i liniștit acum,
Dar năvalnic vuiet vine
De pe drum.

Sunt copii. Cu multe sănii,
De pe coastă vin țipând
Și se-mping și sar râzând;
Prin zăpadă fac mătănii;
Vrând-nevrând.""",
    ),
  ),
  "asa_e_toamna_totdeauna" to PoemEntry(
    header = PoemHeader(
      poemId = "asa_e_toamna_totdeauna",
      title = "Așa e toamna totdeauna",
      image = PoemImages.GOLDEN_AUTUMN_CARPET,
    ),
    content = PoemContent(
      poem = """Din nucul verde și frumos
O frunză cade și încă una,
Pân' se așterne un covor pufos,
Așa e toamna, totdeauna!

Și păsări zi de zi se duc,
Iar colo mai vezi câte una,
Precum o nucă-n vârf de nuc,
Așa e toamna, totdeauna!

Pe câmp, pe case și pe flori
Frumoase brume-și prind cununa
Și ruginește frunza-n vii,
Așa e toamna totdeauna!""",
    ),
  ),
  "sus_in_poarta_lui_hristos" to PoemEntry(
    header = PoemHeader(
      poemId = "sus_in_poarta_lui_hristos",
      title = "Sus, în poarta lui Hristos",
      image = PoemImages.CHILDREN_SINGING_CAROLS,
    ),
    content = PoemContent(
      poem = """Iar în fundul tichiei
Este-o piatră nestemată
Ce plătește lumea toată,
Țarigradul jumătate
Și Piteștiu' - a treia parte.

Sus, în poarta lui Hristos
Să fii, gazdă, sănătos.""",
    ),
  ),
  "a_venit_primavara" to PoemEntry(
    header = PoemHeader(
      poemId = "a_venit_primavara",
      title = "A venit primăvara",
      image = PoemImages.SPRING_FLOWER_WREATH,
    ),
    content = PoemContent(
      poem = """Eu mă duc acum la ușa
Florilor și bat ușor.
Au dormit destul o iarnă,
Să le scol din somnul lor.""",
    ),
  ),
  "vestitorul_primaverii" to PoemEntry(
    header = PoemHeader(
      poemId = "vestitorul_primaverii",
      title = "Vestitorul primăverii",
      image = PoemImages.SINGLE_SNOWDROP_BLOOM,
    ),
    content = PoemContent(
      poem = """Vestitorul primăverii
A sosit. De sub zăpadă
S-a săltat dând la o parte
Neaua, căutând să vadă.""",
    ),
  ),
  "omul_de_zapada_2" to PoemEntry(
    header = PoemHeader(
      poemId = "omul_de_zapada_2",
      title = "Omul de zăpadă",
      image = PoemImages.WINTER_CARTOON_SNOWMAN,
    ),
    content = PoemContent(
      poem = """Toată stă-n ogradă
Parcă-i o minune,
Omul de zăpadă
Cu ochii de cărbune.

Dintr-un morcov nasul,
Căciulă-i o tigaie
Și-n jur la tot pasul
Mare hărmălaie!

Omul de zăpadă
Parcă se gândește:
„Când o să mă vadă
Soarele, pălește!”

Și soarele pleacă
Și pe dată omul
Se face băltoacă!""",
    ),
  ),
  "iar_la_scris" to PoemEntry(
    header = PoemHeader(
      poemId = "iar_la_scris",
      title = "Iar la scris",
      image = PoemImages.CHILDREN_LEARNING,
    ),
    content = PoemContent(
      poem = """Iar la scris dacă o să uit
Să fie direct poți.
Eu - așa cum îmi minte
La școală să vă distrați!

Să sunați din clopoței,
Chiar de sunteți mititei.
Hai! Hai!""",
    ),
  ),
  "marul" to PoemEntry(
    header = PoemHeader(
      poemId = "marul",
      title = "Mărul",
      image = PoemImages.FRESH_RED_APPLE,
    ),
    content = PoemContent(
      poem = """La-nceput a fost o floare
Și din floarea roditoare
El s-a rotunjit curat,
Verde, mic, neînsemnat.

Tatăl lui, soarele cel mare,
L-a-ncălzit mereu la soare,
L-a hrănit cu îndestulare
Și i-a cântat din frunzare.

Și uite așa dintr-un măr mic
A ajuns un măr voinic,
Mare, roșu, parfumat,
Numai bun pentru mâncat!""",
    ),
  ),
  "spiridusul" to PoemEntry(
    header = PoemHeader(
      poemId = "spiridusul",
      title = "Spiridușul",
      image = PoemImages.CHEERFUL_CHRISTMAS_ELF,
    ),
    content = PoemContent(
      poem = """Eu sunt Micul Spiriduș
Și v-aduc o veste mare:
Moș Crăciun este pe drum
Și o să vină la serbare.
Chiar acum el va sosi,
Daruri ne va împărți!""",
    ),
  ),
  "e_craciunul_azi" to PoemEntry(
    header = PoemHeader(
      poemId = "e_craciunul_azi",
      title = "E Crăciunul azi",
      image = PoemImages.WINTER_SNOW_GLOBE,
    ),
    content = PoemContent(
      poem = """E Crăciunul azi, să știi,
Bradul plin de globuri,
Beteală, lumânările mii,
Bomboane și jucării!

Moș Crăciun, te rog frumos,
Trimite-mi pe horn în jos
Darul cerut în scrisoare.
Am fost cuminte! Serios!""",
    ),
  ),
  "primavara" to PoemEntry(
    header = PoemHeader(
      poemId = "primavara",
      title = "Primăvara",
      image = PoemImages.CHILDREN_WITH_BUTTERFLIES,
    ),
    content = PoemContent(
      poem = """A trecut iarna geroasă,
Câmpul iată-l înverzit,
Rândunica cea voioasă
La noi iarăși a sosit!

Dintr-o creangă-n alta zboară,
Sturzul galben aurit.
Salutare, primăvară,
Timp frumos, bine-ai venit!

Turturelele se-ngână,
Mii de fluturi vezi zburând
Și pe harnica albină
Din flori miere adunând.

Cântă cucu-n dumbrăvioară,
În copacul înflorit.
Salutare, primăvară,
Timp frumos, bine-ai venit!""",
    ),
  ),
  "mama" to PoemEntry(
    header = PoemHeader(
      poemId = "mama",
      title = "Mama",
      image = PoemImages.MOTHER_WITH_NEWBORN,
    ),
    content = PoemContent(
      poem = """Să știi, măicuță dragă,
Că eu nu am uitat
Cu câtă dragoste și dor
În brațe m-ai purtat.

Că de-am fost bun,
De-am fost rău,
La fel tu m-ai iubit.
O inimă și-un suflet bun
La tine am găsit.

Și oricât pe lume aș trăi
Și oriunde m-aș afla,
Iubire poate nu găsesc
Ca în privirea ta.""",
    ),
  ),
  "in_ziua_de_pasti" to PoemEntry(
    header = PoemHeader(
      poemId = "in_ziua_de_pasti",
      title = "În ziua de Paști",
      image = PoemImages.EASTER_BUNNY,
    ),
    content = PoemContent(
      poem = """Toți copiii azi se-mbracă
Cu ce au ei mai frumos
Și părinții lor le cântă
Învierea lui Hristos.

Și la masă ciocnesc astăzi
Toți copiii cei cuminți,
Ouă roșii și pestrițe
Cu iubiții lor părinți!

Toți copiii azi sunt darnici,
Căci ei știu că lui Hristos
Îi sunt dragi numai copiii
Cei cu sufletul milos.

Și copiii buni la suflet
Azi cu bucurii dau
Cozonaci și ouă roșii
Celor care nu le au.""",
    ),
  ),
  "trandafirul" to PoemEntry(
    header = PoemHeader(
      poemId = "trandafirul",
      title = "Trandafirul",
      image = PoemImages.RED_ROSE_DRAWING,
    ),
    content = PoemContent(
      poem = """Sunt cel mai frumos din lume,
Trandafir e al meu nume,
Strălucesc în vii culori,
Sunt mai mare peste flori.

Sărut mâna, mamă dragă,
Uite, ți-am adus o floare.
Un cadou mai scump n-am cumpărat,
Când voi fi un pic mai mare.

Fața ta e înflorită
Ca floarea din mânuța mea.
Sărut mâna, mamă dragă,
La mulți ani de ziua ta!""",
    ),
  ),
  "e_ziua_lui" to PoemEntry(
    header = PoemHeader(
      poemId = "e_ziua_lui",
      title = "E ziua lui",
      image = PoemImages.NATIVITY_SCENE,
    ),
    content = PoemContent(
      poem = """Azi e ziua lui Hristos,
Domnul nostru luminos.
Noi toți îl sărbătorim
Cu bucate și cu vin.

Îl iubim toți pe Hristos,
Domnul nostru luminos.
El ajută pe tot omul
Și îl iartă de tot răul.

L-a vestit întâi o stea,
Stea e și-n inima mea.
Că-s băiat ascultător,
De părinți sunt iubitor.""",
    ),
  ),
  "periuta_de_dinti" to PoemEntry(
    header = PoemHeader(
      poemId = "periuta_de_dinti",
      title = "Periuța de dinți",
      image = PoemImages.TODDLER_BRUSHING_TEETH,
    ),
    content = PoemContent(
      poem = """- Dinții ți s-au cariat
De când nu i-ai mai spălat.
Haide, vino și te spală!""",
    ),
  ),
  "prima_zi_de_vara" to PoemEntry(
    header = PoemHeader(
      poemId = "prima_zi_de_vara",
      title = "Prima zi de vară",
      image = PoemImages.GIRL_BUILDING_SANDCASTLE,
    ),
    content = PoemContent(
      poem = """Vara a venit,
Știi c-o iubesc,
Totul e-nflorit,
Păsări ciripesc!

Pomii verzi ne cheamă
La umbră să stăm,
Căci, de bună seamă,
Vrem să ne jucăm!

Iarba ne îmbie
Să ne tolănim;
Trebuie să știi
Ce mult o-ndrăgim!

A venit iară
Prima zi de vară,
Este ziua lor,
A copiilor!""",
    ),
  ),
  "zefirul" to PoemEntry(
    header = PoemHeader(
      poemId = "zefirul",
      title = "Zefirul",
      image = PoemImages.DANDELIONS_IN_BREEZE,
    ),
    content = PoemContent(
      poem = """Sunt vântul blând
Ce lumea ocolesc.
Pe-n drumul meu zburând
Eu multe întâlnesc.

Am văzut în depărtare
Că sosește-n grabă mare
Mult dorita primăvară
În frumoasa noastră țară.""",
    ),
  ),
  "pete_de_zapada" to PoemEntry(
    header = PoemHeader(
      poemId = "pete_de_zapada",
      title = "Pete de zăpadă",
      image = PoemImages.SNOWDROP_CLUSTER,
    ),
    content = PoemContent(
      poem = """Printre pete de zăpadă
Au zărit un ghiocel,
Vin copii să îl vadă,
Parcă e un clopoțel.

M-am gândit să-l dăruiesc
Mamei pe care-o iubesc,
Dar mai sunt aici și nea,
Și-i plăpând de vreme rea,
E pentru bunica mea.

Eu vă cer acum iertare
De v-am fost ascultător,
Dar voi crește! Veți vedea
Ce mai băiat veți avea!""",
    ),
  ),
  "greierasul" to PoemEntry(
    header = PoemHeader(
      poemId = "greierasul",
      title = "Greierașul",
      image = PoemImages.BROWN_CRICKET_ON_LEAF,
    ),
    content = PoemContent(
      poem = """Cri! Cri! Cri!
Eu am ghicit:
Primăvara a sosit!

Cri! Cri! Cri!
Ce bine-mi pare
Că-i frumos, e cald și soare!
Să-mi strunesc chitara mea,
Ca să cânt voios cu ea.
Să m-alint în iarba deasă
Și să am mâncare-aleasă.
Să sorb roua florilor,
Florilor, surorilor.

Lasă lucrul, hai la joc,
S-avem vară cu noroc!""",
    ),
  ),
  "mama_2" to PoemEntry(
    header = PoemHeader(
      poemId = "mama_2",
      title = "Mama",
      image = PoemImages.FAMILY_STANDING_TOGETHER,
    ),
    content = PoemContent(
      poem = """Orice copil are o mamă,
Orice copil are un rost,
Orice copil are un nume
Și steaua lui în univers.

Orice copil are un suflet
Gingaș, plăpând pui ghiocel,
Pe care-l înțelege numai
Mămica lui, mama lui.

Orice copil are și-un tată,
Sub soare are-un loc al lui,
Însă nimic în lumea mare,
Nimic nu e ca mama lui.""",
    ),
  ),
  "inima_de_copil" to PoemEntry(
    header = PoemHeader(
      poemId = "inima_de_copil",
      title = "Inimă de copil",
      author = "Tudor Arghezi",
      image = PoemImages.CHILDREN_FEEDING_BIRDS,
    ),
    content = PoemContent(
      poem = """La cotețul lui dulău
Paznic bun și câine rău,
Vrăbiile se adună
Să prânzească împreună.

Zgribulite în pom cu rod
S-au oprit deocamdată,
Troscă, mac și păsat,
Și dulău a și lătrat.

Voi ați văzut cum știe
Că a pus boabă-n vie
Și au vrăjitorii toți
Mămăligă pentru hoți.""",
    ),
  ),
  "mama_mea_e_cea_mai_buna" to PoemEntry(
    header = PoemHeader(
      poemId = "mama_mea_e_cea_mai_buna",
      title = "Mama mea e cea mai bună",
      image = PoemImages.MOTHER_AND_CHILD_BAKING,
    ),
    content = PoemContent(
      poem = """Dar mama mea e cea mai bună
Și cea mai dragă dintre toate,
Mămica mea e cea mai scumpă,
Neprețuită-ntre comori.""",
    ),
  ),
  "bradul" to PoemEntry(
    header = PoemHeader(
      poemId = "bradul",
      title = "Bradul",
      image = PoemImages.DECORATED_FIR_TREE,
    ),
    content = PoemContent(
      poem = """Maica Domnului Hristos,
Eu îți mulțumesc frumos
Că pe mine m-ai văzut
Și-ajutorul mi-ai cerut!

Pruncului înfășețel
Îi voi face legănel
Și încet îi voi doini
Până când va adormi.

Din rășină, tămâioară
Îi voi aprinde către seară,
Iar din conurile mele
O să-i fac lumânărele
Pân' la răsărit de stele.""",
    ),
  ),
  "toata_ziua_au_dormit" to PoemEntry(
    header = PoemHeader(
      poemId = "toata_ziua_au_dormit",
      title = "Toată ziua au dormit",
      image = PoemImages.SHADY_GREEN_TREE,
    ),
    content = PoemContent(
      poem = """Toată ziua au dormit,
N-au văzut, n-au auzit,
Dar sub ramurile mele
Nici iarbă, nici floricele
Nu pot crește, vă-i umbros
Și frunzișul nu e țepos!

Cum să stea sub el ascuns
Un prunc, nu e cu putință?

Bucuros le-aș ridica,
Dacă ajutor nu-ți da!""",
    ),
  ),
  "boii" to PoemEntry(
    header = PoemHeader(
      poemId = "boii",
      title = "Boii",
      image = PoemImages.WORKING_OXEN,
    ),
    content = PoemContent(
      poem = """Boi, boi, dinainte,
Cu cornițe poleite,
Boi, boi din mijloc,
Cu cornițele de foc,
Boi, boi de la roate,
Cu cornițe-nbelșugate,
Boii-vă roadă codrul,
S-aibă gazda grijă de ei,
Să mai urați, măi flăcăi,
Și se-audă-n munți și văi:
Hăi, hăi!""",
    ),
  ),
  "craciunul_copiilor" to PoemEntry(
    header = PoemHeader(
      poemId = "craciunul_copiilor",
      title = "Crăciunul copiilor",
      author = "Octavian Goga",
      image = PoemImages.CLASSIC_SANTA_CLAUS,
    ),
    content = PoemContent(
      poem = """Dragi copii din țara asta,
Vă mirați voi cum se poate,
Moș Crăciun, din cer de-acolo,
Să le știe toate, toate.

Uite cum: vă spune badea...
Iarna-n noapte, pe zăpadă,
El trimite câte-un înger
La fereastră ca să vadă...

Îngerii se uită-n casă,
Văd și spun, iar Moșul are
Colo-n cer, la el în tindă,
Pe genunchi o carte mare.

Cu condei de-argint el scrie
Ce copil și ce purtare...
Și de-acolo știe Moșul,
Că-i șiret el, lucru mare.""",
    ),
  ),
  "ursuletul" to PoemEntry(
    header = PoemHeader(
      poemId = "ursuletul",
      title = "Ursulețul",
      image = PoemImages.BROWN_TEDDY_BEAR,
    ),
    content = PoemContent(
      poem = """Ursulețul meu nu știe
Nici măcar o poezie,
Dar eu știu câte poftești,
Ți le spun dacă dorești.

Ursu-i tare mititel,
Învăț eu și pentru el.""",
    ),
  ),
  "gradinita" to PoemEntry(
    header = PoemHeader(
      poemId = "gradinita",
      title = "Grădinița",
      image = PoemImages.COLORFUL_SCHOOL_WREATH,
    ),
    content = PoemContent(
      poem = """Grădinița e frumoasă,
Vin aici mulți copii,
Ea este a doua casă,
Care zi de zi,
Ne așteaptă colo-n prag
Ca să învățăm
Tot ce-i dulce și cu drag,
Multe să aflăm.

Despre-o vulpe și un urs,
Despre pomi și flori,
Știu că soarele-a apus
Și răsare-n zori.

Dar la grupa mijlocie,
Vă mai amintiți copii?
Ce mai zarvă, veselie,
Făceam numai nebunii!

Însă anii au trecut,
Am ajuns la grupa mare,
Ne mirăm cât am crescut
Și deștepți, așa se pare!

Pe caiete liniat
Scriem bine și frumos,
Linii drepte și buclate,
Ca un roi și de folos.""",
    ),
  ),
  "amintire_de_la_gradinita" to PoemEntry(
    header = PoemHeader(
      poemId = "amintire_de_la_gradinita",
      title = "Amintire de la grădiniță",
      image = PoemImages.BACK_TO_SCHOOL_BOARD,
    ),
    content = PoemContent(
      poem = """A venit și rândul meu
Să vă părăsesc, nu-i greu!
Câte-am văzut în minte-acum,
Nici nu am timp să vă spun!

Am venit de trei ani aici,
Într-o caldă zi de luni
Și întruna suspinam
Și de mama mă-agățam.

Azi e ultima serbare,
Afară este cald și soare.
Am învățat pe frați, părinți
Să vadă că suntem cuminți!

După trei ani de grădiniță,
Lăsăm și parcuri și portiță,
Astăzi ne luăm un bun rămas:
- Grădiniță, eu te las!
Mă duc la toamnă către școală,
Plin de emoții și sfială.""",
    ),
  ),
  "chipul_meu" to PoemEntry(
    header = PoemHeader(
      poemId = "chipul_meu",
      title = "Chipul meu",
      image = PoemImages.SMILING_BOY_PORTRAIT,
    ),
    content = PoemContent(
      poem = """Atâta o guriță,
Parcă-i garofiță,
Și vorbele cu ea
Și le spun așa.

Astăzi ochișorii
Se deschid în zori,
Cu ei te privesc
Și te urmăresc.

Urechiușe mici și jucăușe,
Eu ascult cu ele
Multe cântecele.

Ăsta-i chipul meu,
Fericit mereu,
Mami îi zâmbesc,
Fiindcă o iubesc.""",
    ),
  ),
  "berzele" to PoemEntry(
    header = PoemHeader(
      poemId = "berzele",
      title = "Berzele",
      image = PoemImages.STORK_IN_NEST,
    ),
    content = PoemContent(
      poem = """Berzele-au făcut cuiburi
Cât o roată de la car,
Colo sus, lângă un nor,
La poarta bunicilor.

Între pomi și frunziș
Cerul li-i acoperiș
Și călătorii în zori,
Berzele au puișori.

Și-i întreabă: „Vreți halva?”
Iar ei dau din cap că da!""",
    ),
  ),
  "rugaciune" to PoemEntry(
    header = PoemHeader(
      poemId = "rugaciune",
      title = "Rugăciune",
      image = PoemImages.CHILD_IN_PRAYER,
    ),
    content = PoemContent(
      poem = """Mă rog mereu de sănătate
Pentru ai mei, s-avem de toate,
S-avem mereu liniște-n casă
Și tot ce trebuie pe masă.

Voi învăța, voi crește bine,
Voi crede-ntotdeauna-n Tine!""",
    ),
  ),
  "noi_umblam_cu_colindatul" to PoemEntry(
    header = PoemHeader(
      poemId = "noi_umblam_cu_colindatul",
      title = "Noi umblăm cu colindatul",
      image = PoemImages.VINTAGE_CAROL_SINGERS,
    ),
    content = PoemContent(
      poem = """Noi umblăm cu colindatul
Și răsună în tot satul
Urarea de sănătate
Și cu mese îmbelșugate.

Noi umblăm din casă-n casă
Și de ger nici nu ne pasă
Și urăm cu voie bună,
C-așa-i datina străbună.""",
    ),
  ),
)

val defaultPoemSections: Map<String, Section> = mapOf(
  "winter_and_christmas" to Section(
    title = "Iarna și Crăciunul",
    poems = listOf(
      defaultPoems.getValue("iarna").header,
      defaultPoems.getValue("am_o_veste_minunata").header,
      defaultPoems.getValue("iepurasul").header,
      defaultPoems.getValue("mos_craciun").header,
      defaultPoems.getValue("omul_de_zapada").header,
      defaultPoems.getValue("iarna_pe_ulita").header,
      defaultPoems.getValue("omul_de_zapada_2").header,
      defaultPoems.getValue("spiridusul").header,
      defaultPoems.getValue("e_craciunul_azi").header,
      defaultPoems.getValue("craciunul_copiilor").header,
      defaultPoems.getValue("ursuletul").header,
    ),
  ),

  "christmas_traditions" to Section(
    title = "Tradiții de Crăciun",
    poems = listOf(
      defaultPoems.getValue("gazduta_de_nu_ne_crezi").header,
      defaultPoems.getValue("boii").header,
      defaultPoems.getValue("noi_umblam_cu_colindatul").header,
    ),
  ),

  "faith_and_religion" to Section(
    title = "Credință și religie",
    poems = listOf(
      defaultPoems.getValue("sus_in_poarta_lui_hristos").header,
      defaultPoems.getValue("e_ziua_lui").header,
      defaultPoems.getValue("bradul").header,
      defaultPoems.getValue("rugaciune").header,
      defaultPoems.getValue("in_ziua_de_pasti").header,
    ),
  ),

  "spring_and_easter" to Section(
    title = "Primăvara și Paștele",
    poems = listOf(
      defaultPoems.getValue("a_venit_primavara").header,
      defaultPoems.getValue("vestitorul_primaverii").header,
      defaultPoems.getValue("primavara").header,
      defaultPoems.getValue("zefirul").header,
      defaultPoems.getValue("greierasul").header,
      defaultPoems.getValue("pete_de_zapada").header,
    ),
  ),

  "summer_and_autumn" to Section(
    title = "Vara și toamna",
    poems = listOf(
      defaultPoems.getValue("prima_zi_de_vara").header,
      defaultPoems.getValue("asa_e_toamna_totdeauna").header,
      defaultPoems.getValue("marul").header,
    ),
  ),

  "mother_and_family" to Section(
    title = "Mama și familia",
    poems = listOf(
      defaultPoems.getValue("mama_mea").header,
      defaultPoems.getValue("mai_invatat_ca_sa_cant").header,
      defaultPoems.getValue("sfatul_tau_mama").header,
      defaultPoems.getValue("mama").header,
      defaultPoems.getValue("mama_2").header,
      defaultPoems.getValue("mama_mea_e_cea_mai_buna").header,
      defaultPoems.getValue("trandafirul").header,
    ),
  ),

  "school_and_kindergarten" to Section(
    title = "Școala și grădinița",
    poems = listOf(
      defaultPoems.getValue("invatatoarea").header,
      defaultPoems.getValue("iar_la_scris").header,
      defaultPoems.getValue("gradinita").header,
      defaultPoems.getValue("amintire_de_la_gradinita").header,
    ),
  ),

  "children_and_everyday_life" to Section(
    title = "Copiii și viața de zi cu zi",
    poems = listOf(
      defaultPoems.getValue("periuta_de_dinti").header,
      defaultPoems.getValue("chipul_meu").header,
      defaultPoems.getValue("inima_de_copil").header,
    ),
  ),

  "animals_and_nature" to Section(
    title = "Animale și natură",
    poems = listOf(
      defaultPoems.getValue("iedul_cel_mic").header,
      defaultPoems.getValue("berzele").header,
    ),
  ),
)

val defaultPoemSectionsOrder: List<String> = listOf(
  "winter_and_christmas",
  "christmas_traditions",
  "faith_and_religion",
  "spring_and_easter",
  "summer_and_autumn",
  "mother_and_family",
  "school_and_kindergarten",
  "children_and_everyday_life",
  "animals_and_nature",
)
