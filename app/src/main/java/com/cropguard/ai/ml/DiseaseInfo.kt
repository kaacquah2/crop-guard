package com.cropguard.ai.ml

data class DiseaseInfo(
    val displayName: String,
    val cropType: String,
    val cause: String,
    val isHealthy: Boolean,
    val treatments: List<String>
)

object DiseaseDatabase {

    private val data: Map<String, DiseaseInfo> = mapOf(
        "Apple___Apple_scab" to DiseaseInfo(
            displayName = "Apple Scab",
            cropType = "Apple",
            cause = "Caused by the fungus Venturia inaequalis",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy fallen infected leaves to reduce spore sources",
                "Apply a copper-based or sulfur fungicide at bud break and repeat every 7–10 days",
                "Prune trees to improve airflow and reduce humidity inside the canopy",
                "Avoid overhead irrigation — water at the base of the tree",
                "Consult an agronomist if more than 30% of the tree is affected"
            )
        ),
        "Apple___Black_rot" to DiseaseInfo(
            displayName = "Apple Black Rot",
            cropType = "Apple",
            cause = "Caused by the fungus Botryosphaeria obtusa",
            isHealthy = false,
            treatments = listOf(
                "Prune out all dead or infected branches at least 15 cm below visible damage",
                "Remove mummified fruit from the tree and ground immediately",
                "Apply captan or thiophanate-methyl fungicide during the growing season",
                "Avoid wounding the tree during pruning — wounds are entry points",
                "Consult an agronomist if infection has spread to the trunk"
            )
        ),
        "Apple___Cedar_apple_rust" to DiseaseInfo(
            displayName = "Cedar Apple Rust",
            cropType = "Apple",
            cause = "Caused by the fungus Gymnosporangium juniperi-virginianae",
            isHealthy = false,
            treatments = listOf(
                "Remove nearby juniper or cedar trees which host the alternate stage of the fungus",
                "Apply myclobutanil or mancozeb fungicide from pink bud stage through petal fall",
                "Do not plant apple trees near juniper or red cedar trees",
                "Rake and destroy fallen leaves in autumn",
                "Consult an agronomist for the right fungicide schedule in your area"
            )
        ),
        "Apple___healthy" to DiseaseInfo(
            displayName = "Healthy Apple",
            cropType = "Apple",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Continue regular watering — deep watering once a week is better than light daily watering",
                "Monitor weekly for any new spots, lesions, or yellowing",
                "Apply a balanced fertiliser in early spring before new growth appears"
            )
        ),
        "Blueberry___healthy" to DiseaseInfo(
            displayName = "Healthy Blueberry",
            cropType = "Blueberry",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Keep soil pH between 4.5 and 5.5 — blueberries need acidic soil",
                "Mulch around the base to retain moisture and suppress weeds",
                "Inspect for mites or aphids on the underside of leaves each week"
            )
        ),
        "Cherry_(including_sour)___Powdery_mildew" to DiseaseInfo(
            displayName = "Cherry Powdery Mildew",
            cropType = "Cherry",
            cause = "Caused by the fungus Podosphaera clandestina",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy all infected shoots and leaves immediately",
                "Apply potassium bicarbonate or sulfur-based fungicide every 7 days",
                "Improve airflow by thinning dense branches with careful pruning",
                "Avoid excess nitrogen fertiliser — it promotes lush growth that is more susceptible",
                "Consult an agronomist if the entire canopy is affected"
            )
        ),
        "Cherry_(including_sour)___healthy" to DiseaseInfo(
            displayName = "Healthy Cherry",
            cropType = "Cherry",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Water deeply once or twice a week rather than frequent shallow watering",
                "Apply a layer of mulch to keep roots cool and moist during dry periods",
                "Check for signs of brown rot or powdery mildew every week during flowering"
            )
        ),
        "Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot" to DiseaseInfo(
            displayName = "Maize Grey Leaf Spot",
            cropType = "Maize",
            cause = "Caused by the fungus Cercospora zeae-maydis",
            isHealthy = false,
            treatments = listOf(
                "Plant resistant maize varieties in future seasons",
                "Apply azoxystrobin or pyraclostrobin fungicide at tasseling stage",
                "Rotate crops — do not plant maize in the same field two seasons in a row",
                "Till the soil after harvest to bury infected crop residue",
                "Consult an agronomist if more than half the leaves on the plant are affected"
            )
        ),
        "Corn_(maize)___Common_rust_" to DiseaseInfo(
            displayName = "Maize Common Rust",
            cropType = "Maize",
            cause = "Caused by the fungus Puccinia sorghi",
            isHealthy = false,
            treatments = listOf(
                "Plant rust-resistant maize varieties where available",
                "Apply mancozeb or chlorothalonil fungicide at first sign of rust pustules",
                "Scout fields weekly from vegetative stage onwards — catch it early",
                "Remove and burn heavily infected plants to slow the spread",
                "Consult an agronomist if the infection appears before silking stage"
            )
        ),
        "Corn_(maize)___Northern_Leaf_Blight" to DiseaseInfo(
            displayName = "Maize Northern Leaf Blight",
            cropType = "Maize",
            cause = "Caused by the fungus Exserohilum turcicum",
            isHealthy = false,
            treatments = listOf(
                "Remove and burn infected leaves immediately to reduce spread",
                "Apply mancozeb or chlorothalonil fungicide every 10–14 days",
                "Plant resistant hybrid varieties in the next season",
                "Rotate crops — avoid planting maize on the same field consecutively",
                "Consult an agronomist if spread is covering more than 50% of leaf area"
            )
        ),
        "Corn_(maize)___healthy" to DiseaseInfo(
            displayName = "Healthy Maize",
            cropType = "Maize",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Continue regular watering and monitor for early signs of leaf spots or rust",
                "Apply nitrogen fertiliser at the 6-leaf stage for strong growth",
                "Scout your field weekly — walk through and check leaves on both sides"
            )
        ),
        "Grape___Black_rot" to DiseaseInfo(
            displayName = "Grape Black Rot",
            cropType = "Grape",
            cause = "Caused by the fungus Guignardia bidwellii",
            isHealthy = false,
            treatments = listOf(
                "Remove all infected berries, leaves, and mummified fruit immediately",
                "Apply captan, mancozeb, or myclobutanil fungicide from bud break to veraison",
                "Prune vines to open the canopy and improve airflow",
                "Do not leave any plant debris on the ground — clear and destroy it",
                "Consult an agronomist if more than 20% of the fruit is affected"
            )
        ),
        "Grape___Esca_(Black_Measles)" to DiseaseInfo(
            displayName = "Grape Esca (Black Measles)",
            cropType = "Grape",
            cause = "Caused by a complex of wood-rotting fungi including Phaeomoniella chlamydospora",
            isHealthy = false,
            treatments = listOf(
                "Prune out infected wood — cut at least 30 cm below visible discolouration",
                "Seal pruning wounds immediately with a protective wound paste",
                "Remove and destroy severely affected vines to protect neighbours",
                "Avoid pruning during wet weather when spores spread more easily",
                "Consult an agronomist — there is no curative treatment, prevention is key"
            )
        ),
        "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)" to DiseaseInfo(
            displayName = "Grape Leaf Blight",
            cropType = "Grape",
            cause = "Caused by the fungus Pseudocercospora vitis",
            isHealthy = false,
            treatments = listOf(
                "Remove infected leaves and dispose of them away from the vineyard",
                "Apply copper-based fungicide or mancozeb when symptoms first appear",
                "Ensure good drainage — excess moisture promotes leaf blight",
                "Thin the canopy to improve airflow between leaves",
                "Consult an agronomist if defoliation is occurring early in the season"
            )
        ),
        "Grape___healthy" to DiseaseInfo(
            displayName = "Healthy Grape",
            cropType = "Grape",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Prune vines annually to maintain good shape and canopy airflow",
                "Monitor for downy mildew or powdery mildew weekly during the growing season",
                "Ensure adequate potassium and magnesium levels for good fruit quality"
            )
        ),
        "Orange___Haunglongbing_(Citrus_greening)" to DiseaseInfo(
            displayName = "Citrus Greening (HLB)",
            cropType = "Orange",
            cause = "Caused by the bacterium Candidatus Liberibacter asiaticus, spread by the Asian citrus psyllid",
            isHealthy = false,
            treatments = listOf(
                "There is no cure — remove and destroy infected trees immediately to protect others",
                "Control Asian citrus psyllid with insecticides recommended by your agronomist",
                "Do not move plant material from infected areas to uninfected areas",
                "Plant certified disease-free nursery trees only",
                "Report suspected cases to your local agricultural extension officer immediately"
            )
        ),
        "Peach___Bacterial_spot" to DiseaseInfo(
            displayName = "Peach Bacterial Spot",
            cropType = "Peach",
            cause = "Caused by the bacterium Xanthomonas arboricola pv. pruni",
            isHealthy = false,
            treatments = listOf(
                "Apply copper-based bactericide early in the season before symptoms appear",
                "Prune affected branches and shoots during dry weather",
                "Avoid overhead irrigation — water at the base of the tree",
                "Plant resistant peach varieties in future seasons",
                "Consult an agronomist for a full spray programme specific to your region"
            )
        ),
        "Peach___healthy" to DiseaseInfo(
            displayName = "Healthy Peach",
            cropType = "Peach",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Thin fruit clusters early so each fruit has space to develop properly",
                "Monitor for brown rot or bacterial spot weekly during wet periods",
                "Apply a balanced fertiliser in early spring to support healthy growth"
            )
        ),
        "Pepper,_bell___Bacterial_spot" to DiseaseInfo(
            displayName = "Peach Bacterial Spot",
            cropType = "Bell Pepper",
            cause = "Caused by Xanthomonas campestris pv. vesicatoria",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy infected plant material immediately",
                "Apply copper hydroxide or copper oxychloride spray every 7 days",
                "Avoid working in the field when plants are wet — this spreads bacteria",
                "Do not save seed from infected plants",
                "Consult an agronomist if more than 30% of plants show symptoms"
            )
        ),
        "Pepper,_bell___healthy" to DiseaseInfo(
            displayName = "Healthy Bell Pepper",
            cropType = "Bell Pepper",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Water consistently — irregular watering causes blossom end rot",
                "Apply calcium fertiliser if fruit shows dark leathery patches at the bottom",
                "Scout weekly for aphids and bacterial spot on the underside of leaves"
            )
        ),
        "Potato___Early_blight" to DiseaseInfo(
            displayName = "Potato Early Blight",
            cropType = "Potato",
            cause = "Caused by the fungus Alternaria solani",
            isHealthy = false,
            treatments = listOf(
                "Remove infected leaves and plant debris from the field immediately",
                "Apply mancozeb or chlorothalonil fungicide every 7–10 days",
                "Ensure adequate potassium and nitrogen fertilisation to reduce susceptibility",
                "Rotate crops — do not plant potatoes in the same field for at least 2 seasons",
                "Consult an agronomist if the disease has spread to more than half the plant"
            )
        ),
        "Potato___Late_blight" to DiseaseInfo(
            displayName = "Potato Late Blight",
            cropType = "Potato",
            cause = "Caused by the water mould Phytophthora infestans",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy all infected plant material immediately — do not compost it",
                "Apply metalaxyl-M or cymoxanil fungicide within 24 hours of first symptoms",
                "Avoid overhead irrigation — late blight spreads rapidly in wet, cool conditions",
                "Hill soil around potato stems to protect tubers from infected runoff",
                "Consult an agronomist urgently — late blight can destroy an entire crop in days"
            )
        ),
        "Potato___healthy" to DiseaseInfo(
            displayName = "Healthy Potato",
            cropType = "Potato",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Hill soil around stems as plants grow to encourage more tuber formation",
                "Monitor weekly for late blight — dark water-soaked spots spread very fast",
                "Keep irrigation consistent and avoid waterlogging, which promotes root rot"
            )
        ),
        "Raspberry___healthy" to DiseaseInfo(
            displayName = "Healthy Raspberry",
            cropType = "Raspberry",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Prune out old canes after harvest to encourage strong new growth",
                "Apply mulch around the base to retain moisture and suppress weeds",
                "Watch for signs of cane blight or grey mold during wet seasons"
            )
        ),
        "Soybean___healthy" to DiseaseInfo(
            displayName = "Healthy Soybean",
            cropType = "Soybean",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Inoculate seeds with Rhizobium bacteria before planting if not done before",
                "Scout for soybean rust and aphids during the flowering and pod-fill stages",
                "Ensure adequate phosphorus for good root and pod development"
            )
        ),
        "Squash___Powdery_mildew" to DiseaseInfo(
            displayName = "Squash Powdery Mildew",
            cropType = "Squash",
            cause = "Caused by the fungi Podosphaera xanthii and Erysiphe cichoracearum",
            isHealthy = false,
            treatments = listOf(
                "Remove heavily infected leaves and discard them away from the garden",
                "Apply potassium bicarbonate or neem oil spray every 7 days",
                "Water at the base — avoid getting leaves wet",
                "Ensure good plant spacing to improve airflow",
                "Consult an agronomist if the whole vine is covered — it may be too late to save"
            )
        ),
        "Strawberry___Leaf_scorch" to DiseaseInfo(
            displayName = "Strawberry Leaf Scorch",
            cropType = "Strawberry",
            cause = "Caused by the fungus Diplocarpon earlianum",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy infected leaves during and after the growing season",
                "Apply myclobutanil or captan fungicide at 10-day intervals",
                "Do not overhead irrigate — water at soil level",
                "Improve plant spacing for better airflow",
                "Consult an agronomist if plants are defoliating early in the season"
            )
        ),
        "Strawberry___healthy" to DiseaseInfo(
            displayName = "Healthy Strawberry",
            cropType = "Strawberry",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Remove runners regularly to direct energy into fruit production",
                "Mulch around plants with straw to keep fruit clean and soil moist",
                "Check for grey mold on fruit and leaf scorch on leaves each week"
            )
        ),
        "Tomato___Bacterial_spot" to DiseaseInfo(
            displayName = "Tomato Bacterial Spot",
            cropType = "Tomato",
            cause = "Caused by Xanthomonas campestris pv. vesicatoria",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy infected leaves and fruit immediately",
                "Apply copper hydroxide spray every 5–7 days",
                "Avoid working in the field when plants are wet to prevent spread",
                "Do not save seed from infected plants",
                "Consult an agronomist if more than 30% of plants are affected"
            )
        ),
        "Tomato___Early_blight" to DiseaseInfo(
            displayName = "Tomato Early Blight",
            cropType = "Tomato",
            cause = "Caused by the fungus Alternaria solani",
            isHealthy = false,
            treatments = listOf(
                "Remove lower infected leaves and dispose of them away from the field",
                "Apply mancozeb or chlorothalonil fungicide every 7 days",
                "Stake plants to keep them off the ground",
                "Mulch around the base to prevent soil splash spreading spores",
                "Consult an agronomist if symptoms have spread above the middle of the plant"
            )
        ),
        "Tomato___Late_blight" to DiseaseInfo(
            displayName = "Tomato Late Blight",
            cropType = "Tomato",
            cause = "Caused by the water mould Phytophthora infestans",
            isHealthy = false,
            treatments = listOf(
                "Remove and burn all infected plant material immediately",
                "Apply metalaxyl or cymoxanil-based fungicide within 24 hours",
                "Stop all overhead irrigation immediately",
                "Check neighbouring plots — late blight spreads very fast by wind and rain",
                "Consult an agronomist urgently — your entire crop can be lost in a week"
            )
        ),
        "Tomato___Leaf_Mold" to DiseaseInfo(
            displayName = "Tomato Leaf Mold",
            cropType = "Tomato",
            cause = "Caused by the fungus Passalora fulva",
            isHealthy = false,
            treatments = listOf(
                "Improve ventilation in the growing area — open vents and thin foliage",
                "Apply chlorothalonil or mancozeb fungicide every 7 days",
                "Avoid overhead watering — water at the base of the plant",
                "Remove and destroy heavily infected leaves",
                "Consult an agronomist if you are growing in a greenhouse and mold is spreading"
            )
        ),
        "Tomato___Septoria_leaf_spot" to DiseaseInfo(
            displayName = "Tomato Septoria Leaf Spot",
            cropType = "Tomato",
            cause = "Caused by the fungus Septoria lycopersici",
            isHealthy = false,
            treatments = listOf(
                "Remove infected lower leaves immediately — do not compost them",
                "Apply mancozeb or copper-based fungicide every 7–10 days",
                "Stake plants and mulch the base to prevent soil splash",
                "Rotate tomatoes with unrelated crops for at least 2 seasons",
                "Consult an agronomist if the disease has moved above the middle of the plant"
            )
        ),
        "Tomato___Spider_mites Two-spotted_spider_mite" to DiseaseInfo(
            displayName = "Tomato Spider Mites",
            cropType = "Tomato",
            cause = "Infestation by Tetranychus urticae (two-spotted spider mite)",
            isHealthy = false,
            treatments = listOf(
                "Spray plants forcefully with water to dislodge mites from leaf undersides",
                "Apply abamectin or bifenazate miticide — rotate chemicals to prevent resistance",
                "Introduce predatory mites (Phytoseiulus persimilis) as biological control",
                "Remove heavily infested leaves and destroy them",
                "Consult an agronomist if mite populations are very high or spreading rapidly"
            )
        ),
        "Tomato___Target_Spot" to DiseaseInfo(
            displayName = "Tomato Target Spot",
            cropType = "Tomato",
            cause = "Caused by the fungus Corynespora cassiicola",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy infected leaves from the lower canopy",
                "Apply azoxystrobin or difenoconazole fungicide every 10–14 days",
                "Avoid working in wet fields to prevent spreading fungal spores",
                "Improve plant spacing to reduce canopy humidity",
                "Consult an agronomist if fruit is also showing lesions"
            )
        ),
        "Tomato___Tomato_Yellow_Leaf_Curl_Virus" to DiseaseInfo(
            displayName = "Tomato Yellow Leaf Curl Virus",
            cropType = "Tomato",
            cause = "Caused by TYLCV, transmitted by the silverleaf whitefly (Bemisia tabaci)",
            isHealthy = false,
            treatments = listOf(
                "There is no cure — remove and destroy infected plants immediately",
                "Control whitefly populations with imidacloprid or thiamethoxam insecticide",
                "Install yellow sticky traps to monitor and reduce whitefly numbers",
                "Use reflective mulch or row covers to deter whiteflies",
                "Plant certified virus-free seedlings and use resistant varieties in future"
            )
        ),
        "Tomato___Tomato_mosaic_virus" to DiseaseInfo(
            displayName = "Tomato Mosaic Virus",
            cropType = "Tomato",
            cause = "Caused by Tomato mosaic virus (ToMV), spread by contact and contaminated tools",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy infected plants — there is no chemical cure",
                "Disinfect all tools with 10% bleach or 70% alcohol before and after use",
                "Wash hands thoroughly before handling plants",
                "Do not smoke near plants — tobacco can carry related viruses",
                "Plant certified virus-free seed and resistant varieties in future seasons"
            )
        ),
        "Tomato___healthy" to DiseaseInfo(
            displayName = "Healthy Tomato",
            cropType = "Tomato",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Water consistently at the base — irregular watering causes blossom end rot",
                "Remove suckers regularly and stake plants to keep fruit off the ground",
                "Scout the underside of leaves weekly for early blight, mold, or mites"
            )
        ),
        "Cassava_Bacterial_Blight" to DiseaseInfo(
            displayName = "Cassava Bacterial Blight",
            cropType = "Cassava",
            cause = "Caused by Xanthomonas axonopodis pv. manihotis bacteria",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy all infected stems and leaves immediately",
                "Apply copper-based bactericide (copper oxychloride) every 14 days",
                "Avoid working in the field when plants are wet to prevent spread",
                "Disinfect farming tools with bleach solution between plants",
                "Use certified disease-free cassava cuttings for replanting",
                "Consult an agronomist if more than 20% of plants are affected"
            )
        ),
        "Cassava_Brown_Streak_Disease" to DiseaseInfo(
            displayName = "Cassava Brown Streak Disease",
            cropType = "Cassava",
            cause = "Caused by Cassava brown streak virus transmitted by whiteflies",
            isHealthy = false,
            treatments = listOf(
                "Remove and burn all infected plants — no cure exists for infected plants",
                "Control whitefly population with neem-based insecticide spray",
                "Plant resistant varieties such as Kibaha and Kizimbani",
                "Use virus-free planting material from certified sources only",
                "Avoid replanting cassava immediately in the same field",
                "Monitor neighbouring farms — this disease spreads quickly"
            )
        ),
        "Cassava_Green_Mottle" to DiseaseInfo(
            displayName = "Cassava Green Mottle",
            cropType = "Cassava",
            cause = "Caused by Cassava green mottle virus spread by mealybugs",
            isHealthy = false,
            treatments = listOf(
                "Remove heavily infected leaves and dispose away from the farm",
                "Apply insecticide to control mealybug population",
                "Introduce natural predators such as ladybirds where possible",
                "Avoid moving planting material from infected to healthy farms",
                "Plant tolerant cassava varieties recommended for your region"
            )
        ),
        "Cassava_Mosaic_Disease" to DiseaseInfo(
            displayName = "Cassava Mosaic Disease",
            cropType = "Cassava",
            cause = "Caused by African Cassava Mosaic Virus transmitted by whiteflies",
            isHealthy = false,
            treatments = listOf(
                "Remove and burn all severely infected plants immediately",
                "Spray neem oil or insecticidal soap to reduce whitefly numbers",
                "Plant resistant varieties: TME 419, IFAD, or Oko-iyawo",
                "Never use cuttings from mosaic-infected plants for replanting",
                "Keep the farm free of weeds that provide shelter for whiteflies",
                "Inspect new planting material carefully before introducing to farm"
            )
        ),
        "Cassava_Healthy" to DiseaseInfo(
            displayName = "Healthy Cassava",
            cropType = "Cassava",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Water adequately — cassava needs 1000–1500mm of rainfall annually",
                "Apply NPK fertilizer at planting and again 8 weeks after",
                "Weed regularly for the first 3 months to reduce competition",
                "Inspect leaves weekly for early signs of mosaic or blight",
                "Harvest between 8–24 months depending on your variety",
                "Store harvested cassava in a cool dry place within 2 days of harvest"
            )
        ),
        "Rice_Blast" to DiseaseInfo(
            displayName = "Rice Blast",
            cropType = "Rice",
            cause = "Caused by Magnaporthe oryzae fungus — most destructive rice disease globally",
            isHealthy = false,
            treatments = listOf(
                "Apply tricyclazole or isoprothiolane fungicide at first sign of lesions",
                "Avoid excessive nitrogen fertilizer which promotes blast susceptibility",
                "Drain fields periodically to reduce humidity at leaf level",
                "Remove and burn infected plant debris after harvest",
                "Plant blast-resistant varieties recommended for your region",
                "Do not plant in low-lying areas with poor air circulation"
            )
        ),
        "Rice_Brown_Spot" to DiseaseInfo(
            displayName = "Rice Brown Spot",
            cropType = "Rice",
            cause = "Caused by Helminthosporium oryzae fungus, worsened by nutrient deficiency",
            isHealthy = false,
            treatments = listOf(
                "Apply mancozeb or iprodione fungicide to affected plants",
                "Correct potassium deficiency with potash fertilizer application",
                "Ensure adequate soil nutrition — brown spot thrives in poor soils",
                "Use hot water seed treatment (53°C for 10–12 minutes) before planting",
                "Remove infected plant debris from the field after harvest",
                "Avoid water stress — maintain consistent soil moisture"
            )
        ),
        "Rice_Leaf_Blight" to DiseaseInfo(
            displayName = "Rice Bacterial Leaf Blight",
            cropType = "Rice",
            cause = "Caused by Xanthomonas oryzae pv. oryzae bacteria",
            isHealthy = false,
            treatments = listOf(
                "Drain the field immediately to reduce bacteria spread through water",
                "Apply copper-based bactericide to slow progression",
                "Avoid flood irrigation which spreads the bacteria between plants",
                "Remove and destroy infected plant material",
                "Plant resistant varieties for your next crop cycle",
                "Reduce nitrogen fertilizer — excess nitrogen worsens blight severity"
            )
        ),
        "Rice_Healthy" to DiseaseInfo(
            displayName = "Healthy Rice",
            cropType = "Rice",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Maintain 2–5cm standing water during tillering and heading stages",
                "Apply nitrogen fertilizer in split doses — not all at once",
                "Keep field bunds intact to control water levels",
                "Inspect plants weekly especially during humid weather",
                "Harvest when 80–85% of grains are golden yellow",
                "Dry harvested rice to below 14% moisture before storage"
            )
        ),
        "Banana_Black_Sigatoka" to DiseaseInfo(
            displayName = "Black Sigatoka Leaf Spot",
            cropType = "Banana",
            cause = "Caused by Mycosphaerella fijiensis fungus — most serious banana disease",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy all severely infected leaves immediately",
                "Apply systemic fungicide (propiconazole or trifloxystrobin) every 3 weeks",
                "Ensure good drainage — wet conditions accelerate disease spread",
                "Remove dead leaves from the base of the plant regularly",
                "Space plants adequately to improve air circulation",
                "Avoid overhead irrigation which keeps leaves wet for long periods"
            )
        ),
        "Banana_Fusarium_Wilt" to DiseaseInfo(
            displayName = "Banana Fusarium Wilt (Panama Disease)",
            cropType = "Banana",
            cause = "Caused by Fusarium oxysporum f.sp. cubense soil fungus — no chemical cure",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy infected plants including the corm — do not compost",
                "Do not replant susceptible varieties in the same soil for at least 20 years",
                "Disinfect all tools with 10% bleach solution before moving to new areas",
                "Plant resistant varieties such as FHIA-01 or Cavendish alternatives",
                "Improve soil drainage — waterlogged soils accelerate disease spread",
                "Report outbreak to your local agricultural extension officer immediately"
            )
        ),
        "Banana_Healthy" to DiseaseInfo(
            displayName = "Healthy Banana",
            cropType = "Banana",
            cause = "",
            isHealthy = true,
            treatments = listOf(
                "Remove oldest outer leaves regularly to improve air circulation",
                "Apply mulch around the base to retain moisture and suppress weeds",
                "Fertilize every 2 months with a balanced NPK plus magnesium",
                "Ensure consistent watering — bananas need 25–50mm of water per week",
                "Remove all but one or two suckers to focus plant energy",
                "Harvest when fingers are plump and angular edges have rounded off"
            )
        ),
        "Banana_Insect_Pest" to DiseaseInfo(
            displayName = "Banana Insect Pest Damage",
            cropType = "Banana",
            cause = "Damage from banana weevils, thrips, or nematodes attacking roots and pseudostem",
            isHealthy = false,
            treatments = listOf(
                "Inspect the base of the pseudostem for weevil entry holes",
                "Apply carbofuran granules around the base for weevil control",
                "Use pheromone traps to monitor and reduce weevil populations",
                "Remove and destroy heavily infested plants",
                "Treat planting material with hot water (55°C for 20 minutes) before planting",
                "Keep the area around plants clean and free of decaying material"
            )
        ),
        "Banana_Moko_Disease" to DiseaseInfo(
            displayName = "Banana Moko Disease",
            cropType = "Banana",
            cause = "Caused by Ralstonia solanacearum bacteria — spreads through tools and insects",
            isHealthy = false,
            treatments = listOf(
                "Remove and destroy all infected plants including underground corms",
                "Disinfect all cutting tools between plants with bleach or fire",
                "Bag flower buds to prevent insect transmission between plants",
                "Do not replant banana in infected soil for at least 6 months",
                "Avoid moving soil, tools, or plant material from infected areas",
                "Report the outbreak to your agricultural extension officer"
            )
        ),
        "Banana_Yellow_Sigatoka" to DiseaseInfo(
            displayName = "Yellow Sigatoka Leaf Spot",
            cropType = "Banana",
            cause = "Caused by Mycosphaerella musicola fungus — less severe than Black Sigatoka",
            isHealthy = false,
            treatments = listOf(
                "Remove infected leaves showing yellow streaks and spots",
                "Apply mancozeb or chlorothalonil fungicide every 3–4 weeks",
                "Improve drainage and air circulation around plants",
                "Avoid wetting leaves during irrigation",
                "Apply potassium fertilizer to improve plant resistance",
                "Monitor regularly — early treatment prevents severe yield loss"
            )
        ),
        "Groundnut_Early_Leaf_Spot" to DiseaseInfo(
            displayName = "Groundnut Early Leaf Spot",
            cropType = "Groundnut",
            cause = "Caused by Cercospora arachidicola fungus — most common groundnut disease in Ghana",
            isHealthy = false,
            treatments = listOf(
                "Apply chlorothalonil or mancozeb fungicide at first sign of spots",
                "Repeat fungicide application every 14 days during wet season",
                "Remove and destroy heavily infected leaves to reduce spore load",
                "Avoid overhead irrigation which keeps foliage wet",
                "Ensure adequate spacing between plants for air circulation",
                "Rotate crops — do not plant groundnut in the same field consecutively",
                "Plant resistant varieties recommended by Ghana's CSIR-PGRRI"
            )
        )
    )

    fun getInfo(label: String): DiseaseInfo = data[label] ?: DiseaseInfo(
        displayName = label.replace("___", " — ").replace("_", " "),
        cropType = label.substringBefore("___").replace("_", " "),
        cause = "Unknown cause",
        isHealthy = label.endsWith("healthy", ignoreCase = true),
        treatments = if (label.endsWith("healthy", ignoreCase = true)) {
            listOf(
                "Continue regular watering and monitor the plant weekly",
                "Apply a balanced fertiliser appropriate for this crop type",
                "Consult an agronomist if you notice any new symptoms"
            )
        } else {
            listOf(
                "Remove infected plant material and dispose of it away from the field",
                "Apply an appropriate fungicide or bactericide based on the cause",
                "Consult a local agronomist or extension officer for treatment advice"
            )
        }
    )

    fun isHealthyLabel(label: String): Boolean =
        label.endsWith("healthy", ignoreCase = true)

    fun getAllDiseases(): List<DiseaseInfo> = data.values.toList()

    fun getAllLabels(): List<String> = data.keys.toList().sorted()
}
