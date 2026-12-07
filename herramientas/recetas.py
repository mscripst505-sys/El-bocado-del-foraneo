import json, os
# ---------- Ingredientes ----------
G = {
 "Verduras": [("jitomate","Jitomate"),("cebolla","Cebolla"),("ajo","Ajo"),("chile_serrano","Chile serrano"),("chile_jalapeno","Chile jalapeño"),
   ("chile_poblano","Chile poblano"),("tomate_verde","Tomate verde"),("papa","Papa"),("calabacita","Calabacita"),("zanahoria","Zanahoria"),
   ("elote","Elote (granos)"),("nopales","Nopales"),("aguacate","Aguacate"),("lechuga","Lechuga"),("cilantro","Cilantro"),("limon","Limón"),
   ("champinones","Champiñones"),("pepino","Pepino"),("ejotes","Ejotes"),("brocoli","Brócoli"),("chicharos","Chícharos"),("repollo","Repollo (col)")],
 "Carnes y huevo": [("huevo","Huevo"),("pollo","Pollo (pechuga)"),("carne_molida","Carne molida"),("bistec","Bistec de res"),("chorizo","Chorizo"),
   ("jamon","Jamón"),("salchicha","Salchicha"),("atun","Atún en lata"),("tocino","Tocino")],
 "Lácteos": [("leche","Leche"),("crema","Crema"),("queso_fresco","Queso fresco"),("queso_derretir","Queso para derretir (Oaxaca o manchego)"),
   ("mantequilla","Mantequilla"),("yogur","Yogur natural"),("leche_condensada","Leche condensada"),("leche_evaporada","Leche evaporada")],
 "Tortillas y pan": [("tortilla_maiz","Tortillas de maíz"),("tortilla_harina","Tortillas de harina"),("bolillo","Bolillo"),("pan_caja","Pan de caja"),
   ("tostadas","Tostadas")],
 "Despensa": [("arroz","Arroz"),("fideo","Fideo"),("espagueti","Espagueti"),("frijoles","Frijoles cocidos"),("harina","Harina de trigo"),("avena","Avena"),
   ("azucar","Azúcar"),("canela","Canela"),("chocolate","Chocolate de mesa"),("cafe","Café molido"),("jamaica","Flor de jamaica"),("consome","Consomé de pollo en polvo"),
   ("pure_tomate","Puré de tomate"),("chipotle","Chiles chipotles en lata"),("chile_guajillo","Chile guajillo"),("mayonesa","Mayonesa"),("vainilla","Vainilla"),
   ("polvo_hornear","Polvo para hornear"),("totopos","Totopos"),("harina_maiz","Harina de maíz (Maseca)"),
   ("lentejas","Lentejas"),("coditos","Pasta de coditos"),("maizena","Fécula de maíz (Maizena)"),("galletas_maria","Galletas María"),("chile_ancho","Chile ancho")],
 "Frutas": [("platano","Plátano"),("fresa","Fresas"),("manzana","Manzana"),("mango","Mango"),("naranja","Naranja"),("pina","Piña")],
}
BASICOS = [("sal","Sal"),("aceite","Aceite"),("agua","Agua"),("pimienta","Pimienta")]
ingredientes=[]
for g,l in G.items():
    for i,n in l: ingredientes.append({"id":i,"nombre":n,"grupo":g})
for i,n in BASICOS: ingredientes.append({"id":i,"nombre":n,"grupo":"Básicos","basico":True})
ids={x["id"] for x in ingredientes}

def ing(s):
    # "id cant unidad" ; "?id ..." opcional ; cant "-" = al gusto
    op=s.startswith("?"); s=s.lstrip("?")
    p=s.split(" ",2); d={"id":p[0]}
    assert p[0] in ids, p[0]
    if len(p)>1 and p[1]!="-": d["cant"]=float(p[1])
    if len(p)>2: d["unidad"]=p[2]
    if op: d["opcional"]=True
    return d
def paso(s):
    if s.startswith("[") :
        m,t=s[1:].split("]",1); return {"t":t.strip(),"min":int(m)}
    return {"t":s}
R=[]
def r(id,nombre,cat,min_,porc,equipo,desc,ings,pasos,dif="Fácil"):
    R.append({"id":id,"nombre":nombre,"categoria":cat,"minutos":min_,"porciones":porc,"equipo":equipo,"dificultad":dif,
              "descripcion":desc,"ingredientes":[ing(x) for x in ings],"pasos":[paso(x) for x in pasos]})
E=["estufa"]; L=["licuadora"]; EL=["estufa","licuadora"]

# ---------- Desayunos ----------
r("huevos_mexicana","Huevos a la mexicana","desayuno",15,1,E,"El clásico: huevo revuelto con jitomate, cebolla y chile.",
 ["huevo 2 pieza","jitomate 0.5 pieza","cebolla 0.25 pieza","chile_serrano 1 pieza","aceite 1 cda","sal - al gusto","?tortilla_maiz 3 pieza","?frijoles 0.5 taza"],
 ["Pica el jitomate, la cebolla y el chile en cuadritos.","Calienta el aceite en un sartén a fuego medio.","[3]Fríe la cebolla y el chile hasta que la cebolla se vea transparente.",
  "[2]Agrega el jitomate y cocina hasta que suelte su jugo.","Bate los huevos con un poco de sal y viértelos en el sartén.","[3]Revuelve suavemente hasta que el huevo esté cocido. Sirve con tortillas y frijoles."])
r("huevos_rancheros","Huevos rancheros","desayuno",20,1,EL,"Huevos estrellados sobre tortilla con salsa roja.",
 ["huevo 2 pieza","tortilla_maiz 2 pieza","jitomate 1 pieza","cebolla 0.25 pieza","ajo 1 diente","chile_serrano 1 pieza","aceite 2 cda","sal - al gusto","?frijoles 0.5 taza"],
 ["[10]Hierve el jitomate y el chile en agua hasta que se ablanden.","Licúa el jitomate, el chile, la cebolla, el ajo y sal con un poco del agua donde se cocieron.",
  "[5]Calienta 1 cucharada de aceite y fríe la salsa a fuego bajo.","Calienta las tortillas en el sartén con un poco de aceite.","[4]Fríe los huevos estrellados en otro sartén.",
  "Coloca los huevos sobre las tortillas y báñalos con la salsa."])
r("chilaquiles_rojos","Chilaquiles rojos","desayuno",25,1,EL,"Totopos bañados en salsa roja con crema y queso.",
 ["tortilla_maiz 5 pieza","jitomate 2 pieza","chile_guajillo 2 pieza","cebolla 0.25 pieza","ajo 1 diente","aceite 4 cda","sal - al gusto","?crema 2 cda","?queso_fresco 30 g","?huevo 1 pieza"],
 ["Corta las tortillas en triángulos (o usa totopos ya hechos).","[6]Fríe los triángulos en aceite caliente hasta que estén dorados y escúrrelos en servilleta.",
  "[10]Hierve los jitomates y los chiles guajillo (sin semillas) hasta que se ablanden.","Licúa jitomate, chiles, cebolla, ajo y sal con un poco del agua.",
  "[5]Fríe la salsa en una cucharada de aceite a fuego bajo.","Agrega los totopos, revuelve para que se bañen y apaga el fuego.","Sirve con crema, queso y, si quieres, un huevo estrellado encima."],"Media")
r("chilaquiles_verdes","Chilaquiles verdes","desayuno",25,1,EL,"Con salsa de tomate verde, crema y queso.",
 ["tortilla_maiz 5 pieza","tomate_verde 4 pieza","chile_serrano 2 pieza","cebolla 0.25 pieza","ajo 1 diente","cilantro 2 ramita","aceite 4 cda","sal - al gusto","?crema 2 cda","?queso_fresco 30 g","?pollo 0.5 pieza"],
 ["Corta las tortillas en triángulos.","[6]Fríelos en aceite caliente hasta que estén dorados y escúrrelos.","[8]Hierve los tomates verdes y los chiles hasta que cambien de color.",
  "Licúa tomates, chiles, cebolla, ajo, cilantro y sal.","[5]Fríe la salsa en una cucharada de aceite.","Agrega los totopos, revuelve y sirve con crema, queso y pollo deshebrado si tienes."],"Media")
r("huevo_chorizo","Huevo con chorizo","desayuno",12,1,E,"Rápido y con mucho sabor.",
 ["huevo 2 pieza","chorizo 50 g","?cebolla 0.25 pieza","?tortilla_maiz 3 pieza"],
 ["Quita la piel al chorizo y desmorónalo.","[5]Fríelo en un sartén sin aceite (suelta su propia grasa).","Si tienes cebolla, pícala y agrégala un minuto.","Bate los huevos y agrégalos.","[3]Revuelve hasta que estén cocidos. Sirve con tortillas."])
r("huevo_jamon","Huevo con jamón","desayuno",10,1,E,"Para cuando hay prisa.",
 ["huevo 2 pieza","jamon 2 rebanada","aceite 1 cdita","sal - al gusto","?cebolla 0.25 pieza"],
 ["Pica el jamón en cuadritos (y la cebolla, si tienes).","[2]Fríe el jamón en el aceite.","Agrega los huevos batidos con sal.","[3]Revuelve hasta que estén cocidos."])
r("papas_huevo","Papas con huevo","desayuno",20,1,E,"Barato y llenador.",
 ["papa 1 pieza","huevo 2 pieza","cebolla 0.25 pieza","aceite 2 cda","sal - al gusto","?chile_serrano 1 pieza"],
 ["Pela la papa y córtala en cubos pequeños.","[10]Fríe la papa en el aceite a fuego medio, tapada, moviendo de vez en cuando.","Agrega la cebolla (y el chile) picada.","[3]Cocina hasta que la papa esté suave y doradita.",
  "Agrega los huevos batidos con sal y revuelve hasta que se cocinen."])
r("huevos_nopales","Huevos con nopales","desayuno",20,1,E,"Ligero y muy mexicano.",
 ["huevo 2 pieza","nopales 1 taza","jitomate 0.5 pieza","cebolla 0.25 pieza","aceite 1 cda","sal - al gusto","?chile_serrano 1 pieza"],
 ["Corta los nopales en tiritas.","[10]Cocínalos en el sartén con un poco de aceite hasta que suelten y sequen su baba.","Agrega cebolla, jitomate y chile picados.","[3]Cocina unos minutos.",
  "Agrega los huevos batidos con sal y revuelve hasta que se cocinen."])
r("hot_cakes","Hot cakes","desayuno",25,2,E,"Esponjosos, sin necesidad de mezcla en caja.",
 ["harina 1 taza","leche 0.75 taza","huevo 1 pieza","azucar 2 cda","polvo_hornear 2 cdita","mantequilla 1 cda","?vainilla 0.5 cdita","sal - una pizca"],
 ["Derrite la mantequilla (puedes hacerlo en el mismo sartén).","Mezcla la harina, el azúcar, el polvo para hornear y la sal.","Agrega la leche, el huevo, la mantequilla y la vainilla y bate hasta que no haya grumos.",
  "Calienta un sartén a fuego medio-bajo con muy poquita mantequilla.","[2]Vierte un cucharón de mezcla y cocina hasta que salgan burbujas.","[1]Voltea y cocina el otro lado. Repite con el resto."],"Media")
r("avena_platano","Avena con plátano","desayuno",12,1,E,"Calientita, perfecta para mañanas frías.",
 ["avena 0.5 taza","leche 1 taza","platano 1 pieza","canela 1 raja","azucar 1 cda"],
 ["Pon la leche con la canela en una olla.","Cuando empiece a hervir, agrega la avena.","[5]Cocina a fuego bajo moviendo para que no se pegue.","Agrega el azúcar y el plátano en rodajas."])
r("licuado_platano","Licuado de plátano","desayuno",5,1,L,"Desayuno en 5 minutos.",
 ["platano 1 pieza","leche 1 taza","azucar 1 cda","?avena 2 cda","?canela - una pizca"],
 ["Pela el plátano y pártelo en trozos.","Licúa todo hasta que quede espeso y sin grumos.","Sirve frío."])

# ---------- Comidas y guisados ----------
r("arroz_rojo","Arroz rojo","comida",35,2,EL,"El acompañante de todo.",
 ["arroz 1 taza","jitomate 1 pieza","cebolla 0.25 pieza","ajo 1 diente","consome 1 cdita","agua 2 taza","aceite 2 cda","sal - al gusto","?zanahoria 0.5 pieza","?elote 0.25 taza"],
 ["Enjuaga el arroz y escúrrelo muy bien.","Licúa el jitomate, la cebolla y el ajo con 1 taza de agua.","[6]Fríe el arroz en el aceite moviendo hasta que se vea doradito.",
  "Agrega lo licuado, la otra taza de agua, el consomé y las verduras picadas.","Cuando hierva, baja el fuego al mínimo y tapa.","[20]Cocina sin destapar hasta que se seque el líquido.","[5]Apaga y deja reposar tapado antes de servir."],"Media")
r("sopa_fideo","Sopa de fideo","comida",25,2,EL,"La sopa de toda la vida.",
 ["fideo 1 paquete","jitomate 2 pieza","cebolla 0.25 pieza","ajo 1 diente","consome 2 cdita","agua 4 taza","aceite 2 cda","sal - al gusto","?crema 2 cda","?limon 1 pieza"],
 ["[4]Dora el fideo en el aceite moviendo sin parar (cuida que no se queme).","Licúa jitomate, cebolla y ajo con 1 taza de agua.","Cuela lo licuado sobre el fideo y deja que hierva un minuto.",
  "Agrega el resto del agua y el consomé.","[10]Cocina a fuego medio hasta que el fideo esté suave. Prueba de sal.","Sirve con crema o unas gotas de limón."])
r("tinga_pollo","Tinga de pollo","comida",40,2,EL,"Pollo deshebrado en salsa de jitomate y chipotle. Sirve para tostadas o tacos.",
 ["pollo 1 pieza","jitomate 2 pieza","cebolla 1 pieza","ajo 1 diente","chipotle 2 pieza","aceite 2 cda","sal - al gusto","?tostadas 4 pieza","?crema 2 cda"],
 ["[20]Cuece el pollo en agua con sal y un trozo de cebolla.","Deja enfriar un poco y deshébralo.","Licúa los jitomates, el ajo y los chipotles con un poco del caldo.",
  "Corta la cebolla restante en tiras y fríela en el aceite hasta que esté suave.","[8]Agrega la salsa y deja que hierva.","[5]Agrega el pollo, mezcla y cocina hasta que espese."],"Media")
r("picadillo","Picadillo","comida",30,2,E,"Carne molida con papa y zanahoria. Rinde mucho.",
 ["carne_molida 250 g","papa 1 pieza","zanahoria 1 pieza","jitomate 1 pieza","cebolla 0.5 pieza","ajo 1 diente","aceite 1 cda","sal - al gusto","pimienta - al gusto"],
 ["Pica la papa y la zanahoria en cubitos pequeños.","Pica el jitomate, la cebolla y el ajo.","[3]Fríe la cebolla y el ajo en el aceite.","[8]Agrega la carne y cocina moviendo hasta que cambie de color.",
  "Agrega el jitomate, la papa, la zanahoria, sal, pimienta y medio vaso de agua.","[15]Tapa y cocina a fuego bajo hasta que la papa esté suave."])
r("bistec_mexicana","Bistec a la mexicana","comida",25,2,E,"Ideal con arroz y frijoles o en tacos.",
 ["bistec 300 g","jitomate 2 pieza","cebolla 0.5 pieza","chile_serrano 2 pieza","aceite 1 cda","sal - al gusto"],
 ["Corta el bistec en tiras o cuadros.","Pica el jitomate, la cebolla y los chiles.","[8]Fríe la carne en el aceite a fuego alto hasta que se dore.",
  "Agrega la cebolla y el chile y cocina 2 minutos.","[8]Agrega el jitomate y sal, y cocina a fuego medio hasta que se forme una salsita."])
r("calabacitas_mexicana","Calabacitas a la mexicana","comida",20,2,E,"Guisado de verduras sencillo y barato.",
 ["calabacita 2 pieza","jitomate 1 pieza","cebolla 0.25 pieza","chile_serrano 1 pieza","aceite 1 cda","sal - al gusto","?elote 0.5 taza","?queso_fresco 50 g"],
 ["Corta las calabacitas en cubos y pica el jitomate, la cebolla y el chile.","[3]Fríe la cebolla y el chile.","Agrega el jitomate y cocina un minuto.",
  "Agrega las calabacitas, el elote y sal.","[10]Tapa y cocina a fuego bajo hasta que estén suaves.","Si tienes, agrega queso en cubitos al final."])
r("pollo_salsa_verde","Pollo en salsa verde","comida",40,2,EL,"Clásico de comida casera.",
 ["pollo 1 pieza","tomate_verde 5 pieza","chile_serrano 2 pieza","cebolla 0.25 pieza","ajo 1 diente","cilantro 3 ramita","aceite 1 cda","sal - al gusto","?papa 1 pieza"],
 ["Corta el pollo en trozos.","[20]Cuécelo en agua con sal (con la papa en cubos, si usas).","[8]Hierve los tomates y los chiles.","Licúa tomates, chiles, cebolla, ajo, cilantro y sal.",
  "[5]Fríe la salsa en el aceite.","[10]Agrega el pollo (y la papa) con un poco de caldo y cocina hasta que espese."],"Media")
r("caldo_pollo","Caldo de pollo","comida",50,2,E,"Para días fríos o cuando te sientes mal.",
 ["pollo 1 pieza","zanahoria 1 pieza","papa 1 pieza","calabacita 1 pieza","cebolla 0.5 pieza","ajo 1 diente","agua 6 taza","sal - al gusto","?arroz 0.25 taza","?limon 1 pieza","?cilantro 2 ramita"],
 ["Pon el pollo con el agua, la cebolla, el ajo y sal en una olla grande.","[25]Cocina a fuego medio y quita la espuma que salga.","Agrega la zanahoria y la papa en trozos (y el arroz, si usas).",
  "[10]Cocina hasta que la papa esté casi suave.","[5]Agrega la calabacita en trozos.","Sirve con limón y cilantro picado."])
r("enfrijoladas","Enfrijoladas","comida",20,1,EL,"Tortillas bañadas en salsa de frijol.",
 ["tortilla_maiz 4 pieza","frijoles 1 taza","queso_fresco 40 g","aceite 2 cda","sal - al gusto","?crema 2 cda","?cebolla 0.25 pieza","?chipotle 1 pieza"],
 ["Licúa los frijoles con un poco de su caldo o agua hasta que quede una salsa espesa.","[4]Calienta la salsa en un sartén con una cucharada de aceite.","Pasa las tortillas por aceite caliente unos segundos para que no se rompan.",
  "Sumérgelas en la salsa de frijol, dóblalas y acomódalas en el plato.","Sirve con queso, crema y cebolla picada."])
r("entomatadas","Entomatadas","comida",25,1,EL,"Como las enchiladas, pero con salsa de jitomate suave.",
 ["tortilla_maiz 4 pieza","jitomate 2 pieza","cebolla 0.25 pieza","ajo 1 diente","queso_fresco 40 g","aceite 2 cda","sal - al gusto","?crema 2 cda","?pollo 0.5 pieza"],
 ["[10]Hierve los jitomates hasta que se ablanden.","Licúa los jitomates con la cebolla, el ajo y sal.","[5]Fríe la salsa en una cucharada de aceite.","Pasa las tortillas por aceite caliente unos segundos.",
  "Sumérgelas en la salsa, rellénalas de queso (o pollo) y dóblalas.","Sirve con más salsa, crema y queso."])
r("rajas_crema","Rajas con crema","comida",30,2,E,"Chile poblano con crema y elote.",
 ["chile_poblano 2 pieza","crema 0.5 taza","cebolla 0.5 pieza","aceite 1 cda","sal - al gusto","?elote 0.5 taza","?queso_derretir 50 g"],
 ["[8]Asa los chiles directo en la flama de la estufa, volteándolos, hasta que la piel se vea negra.","[10]Mételos en una bolsa cerrada para que suden.","Quítales la piel, las semillas y córtalos en tiras.",
  "[3]Fríe la cebolla en tiras en el aceite.","Agrega las rajas y el elote y cocina 3 minutos.","[3]Agrega la crema, sal y el queso, y cocina a fuego bajo hasta que se derrita."],"Media")
r("papas_chorizo","Papas con chorizo","comida",25,2,E,"Para tacos o tortas.",
 ["papa 2 pieza","chorizo 100 g","cebolla 0.25 pieza","sal - al gusto","?tortilla_maiz 6 pieza"],
 ["[12]Cuece las papas en agua hasta que estén suaves y córtalas en cubos.","[5]Fríe el chorizo desmoronado en un sartén.","Agrega la cebolla picada y cocina un minuto.",
  "[5]Agrega las papas, aplástalas un poco y mezcla hasta que se doren."])
r("espagueti_rojo","Espagueti rojo","comida",25,2,EL,"El de las fiestas, pero fácil.",
 ["espagueti 200 g","jitomate 2 pieza","cebolla 0.25 pieza","ajo 1 diente","crema 0.25 taza","mantequilla 1 cda","sal - al gusto","?queso_fresco 30 g","?chipotle 1 pieza"],
 ["[12]Cuece el espagueti en agua hirviendo con sal y escúrrelo.","Licúa los jitomates con la cebolla, el ajo, la crema, sal (y el chipotle, si te gusta picosito).",
  "[2]Derrite la mantequilla en una olla.","[6]Agrega la salsa y deja que hierva a fuego bajo.","Agrega el espagueti, mezcla y sirve con queso."])
r("atun_mexicana","Atún a la mexicana","comida",10,1,E,"Proteína rápida para tostadas o tacos.",
 ["atun 1 lata","jitomate 1 pieza","cebolla 0.25 pieza","chile_serrano 1 pieza","aceite 1 cdita","sal - al gusto","?tostadas 3 pieza","?limon 1 pieza"],
 ["Escurre el atún.","Pica el jitomate, la cebolla y el chile.","[3]Fríelos en el aceite hasta que se suavicen.","[3]Agrega el atún y sal, y mezcla bien.","Sirve en tostadas con limón."])
r("nopales_guisados","Nopales guisados","comida",25,2,E,"Ligeros y muy baratos.",
 ["nopales 2 taza","jitomate 1 pieza","cebolla 0.25 pieza","chile_serrano 1 pieza","aceite 1 cda","sal - al gusto","?queso_fresco 40 g"],
 ["Corta los nopales en cuadritos.","[12]Cocínalos en un sartén con un poco de aceite, sin tapar, hasta que se seque la baba.","Agrega la cebolla, el jitomate y el chile picados.",
  "[5]Cocina hasta que el jitomate se deshaga. Sirve con queso desmoronado."])

# ---------- Cenas y antojitos ----------
r("quesadillas","Quesadillas","cena",10,1,E,"Lo más fácil del mundo.",
 ["tortilla_maiz 3 pieza","queso_derretir 60 g","?jamon 2 rebanada","?champinones 0.5 taza","?aguacate 0.5 pieza"],
 ["Calienta un sartén o comal a fuego medio.","Pon una tortilla, agrega queso (y lo que tengas) en la mitad y dóblala.","[3]Cocina volteando hasta que el queso se derrita."])
r("sincronizadas","Sincronizadas","cena",10,1,E,"Tortilla de harina con jamón y queso.",
 ["tortilla_harina 2 pieza","jamon 2 rebanada","queso_derretir 50 g","?aguacate 0.5 pieza"],
 ["Pon una tortilla en el sartén caliente.","Agrega queso, jamón y otra capa de queso, y tapa con la otra tortilla.","[4]Cocina volteando hasta que se dore y el queso se derrita. Corta en triángulos."])
r("molletes","Molletes","cena",15,1,E,"Bolillo con frijoles y queso gratinado en sartén.",
 ["bolillo 1 pieza","frijoles 0.5 taza","queso_derretir 50 g","mantequilla 1 cdita","?jitomate 0.5 pieza","?cebolla 0.25 pieza","?chile_serrano 1 pieza"],
 ["Parte el bolillo a la mitad y úntale mantequilla.","[3]Tuéstalo boca abajo en un sartén.","Úntale frijoles machacados y pon queso encima.","[5]Regrésalo al sartén, tapado, a fuego bajo, hasta que el queso se derrita.",
  "Si tienes, sirve con pico de gallo: jitomate, cebolla y chile picados con sal."])
r("tostadas_tinga","Tostadas de tinga","cena",10,1,E,"Usa la tinga que sobró.",
 ["tostadas 3 pieza","pollo 0.5 pieza","frijoles 0.5 taza","?lechuga 1 hoja","?crema 2 cda","?queso_fresco 30 g"],
 ["Calienta la tinga (o pollo deshebrado) y los frijoles.","Unta frijoles en cada tostada.","Pon la tinga encima y termina con lechuga, crema y queso."])
r("burritos_frijol","Burritos de frijol con queso","cena",10,1,E,"Para llevar o cenar rápido.",
 ["tortilla_harina 2 pieza","frijoles 0.5 taza","queso_derretir 50 g","?chorizo 50 g","?aguacate 0.5 pieza"],
 ["Calienta los frijoles machacados (con chorizo, si tienes).","Calienta las tortillas.","Unta frijoles, agrega queso y enrolla.","[2]Dóralos en el sartén para que el queso se derrita."])
r("enchiladas_verdes","Enchiladas verdes","cena",35,1,EL,"Rellenas de pollo y bañadas en salsa verde.",
 ["tortilla_maiz 4 pieza","pollo 0.5 pieza","tomate_verde 4 pieza","chile_serrano 2 pieza","cebolla 0.25 pieza","ajo 1 diente","aceite 3 cda","sal - al gusto","?crema 2 cda","?queso_fresco 30 g"],
 ["[20]Cuece el pollo en agua con sal y deshébralo.","[8]Hierve los tomates y los chiles.","Licúa tomates, chiles, cebolla, ajo y sal.","[5]Fríe la salsa en una cucharada de aceite.",
  "Pasa las tortillas por aceite caliente unos segundos.","Rellénalas de pollo, enróllalas y báñalas con la salsa caliente.","Termina con crema y queso."],"Media")
r("taquitos_dorados","Taquitos dorados","cena",30,1,E,"Crujientes, con crema y salsa.",
 ["tortilla_maiz 5 pieza","pollo 0.5 pieza","aceite 0.5 taza","sal - al gusto","?lechuga 2 hoja","?crema 2 cda","?queso_fresco 30 g"],
 ["[20]Cuece el pollo en agua con sal y deshébralo.","[1]Calienta las tortillas para que no se rompan al enrollarlas.","Pon un poco de pollo en cada tortilla, enrolla apretado y detén con un palillo.",
  "[6]Fríelos en aceite caliente, volteándolos, hasta que estén dorados.","Escúrrelos en servilleta y sirve con lechuga, crema y queso."],"Media")
r("tortas_jamon","Torta de jamón","cena",10,1,E,"La torta de la secundaria.",
 ["bolillo 1 pieza","jamon 3 rebanada","frijoles 0.25 taza","aguacate 0.5 pieza","?queso_derretir 30 g","?jitomate 0.5 pieza","?mayonesa 1 cda","?chile_jalapeno 1 pieza"],
 ["Parte el bolillo y úntale frijoles de un lado y mayonesa del otro.","Agrega jamón, queso, aguacate y jitomate en rodajas.","[3]Si quieres, caliéntala en el sartén aplastándola un poco."])
r("esquites","Esquites","cena",15,1,E,"Elote en vaso, como en la calle.",
 ["elote 1 taza","mantequilla 1 cda","sal - al gusto","?mayonesa 1 cda","?queso_fresco 30 g","?limon 1 pieza","?chile_serrano 1 pieza"],
 ["[8]Cocina los granos de elote con la mantequilla, sal y un chorrito de agua.","Sírvelos en un vaso.","Agrega mayonesa, queso, limón y chile al gusto."])
r("guacamole","Guacamole","cena",10,2,[],"Para totopos, tacos o lo que sea.",
 ["aguacate 2 pieza","jitomate 0.5 pieza","cebolla 0.25 pieza","chile_serrano 1 pieza","cilantro 2 ramita","limon 1 pieza","sal - al gusto","?totopos 1 taza"],
 ["Machaca los aguacates con un tenedor.","Pica finito el jitomate, la cebolla, el chile y el cilantro.","Mezcla todo con el jugo del limón y sal."])
r("salsa_roja","Salsa roja","cena",15,2,EL,"Salsa casera para todo.",
 ["jitomate 2 pieza","chile_serrano 2 pieza","cebolla 0.25 pieza","ajo 1 diente","sal - al gusto"],
 ["[10]Hierve los jitomates y los chiles (o ásalos en un sartén sin aceite).","Licúa con la cebolla, el ajo, sal y un poco del agua."])
r("salsa_verde","Salsa verde","cena",15,2,EL,"Para tacos, chilaquiles o enchiladas.",
 ["tomate_verde 5 pieza","chile_serrano 2 pieza","cebolla 0.25 pieza","ajo 1 diente","cilantro 3 ramita","sal - al gusto"],
 ["[8]Hierve los tomates y los chiles hasta que cambien de color.","Licúa con la cebolla, el ajo, el cilantro y sal."])
r("hotdogs","Hot dogs","cena",10,1,E,"Con jitomate, cebolla y jalapeños.",
 ["salchicha 2 pieza","pan_caja 2 rebanada","?jitomate 0.5 pieza","?cebolla 0.25 pieza","?chile_jalapeno 1 pieza","?mayonesa 1 cda"],
 ["[4]Calienta las salchichas en un sartén o en agua hirviendo.","Calienta el pan en el sartén.","Arma con jitomate, cebolla y jalapeño picados, y mayonesa."])

# ---------- Postres y bebidas ----------
r("arroz_leche","Arroz con leche","postre",40,2,E,"Postre tradicional, calientito o frío.",
 ["arroz 0.5 taza","leche 3 taza","azucar 0.33 taza","canela 1 raja","agua 1 taza","?vainilla 0.5 cdita"],
 ["[15]Cuece el arroz en el agua con la canela hasta que se seque.","Agrega la leche y el azúcar.","[20]Cocina a fuego bajo moviendo de vez en cuando hasta que espese.","Agrega la vainilla y sirve con canela en polvo."],"Media")
r("horchata","Agua de horchata","postre",15,4,L,"Para acompañar la comida.",
 ["arroz 0.5 taza","agua 6 taza","leche 1 taza","azucar 0.5 taza","canela 1 raja","?vainilla 1 cdita"],
 ["Remoja el arroz con la canela en 2 tazas de agua (lo ideal es toda la noche; mínimo 1 hora).","Licúa el arroz, la canela y el agua del remojo.","Cuela y agrega el resto del agua, la leche, el azúcar y la vainilla.","Sirve con hielo."])
r("jamaica","Agua de jamaica","postre",20,4,E,"Refrescante y barata.",
 ["jamaica 0.5 taza","agua 8 taza","azucar 0.5 taza"],
 ["[10]Hierve la jamaica en 2 tazas de agua.","Cuela y mezcla con el resto del agua y el azúcar.","Sirve con hielo."])
r("agua_limon","Agua de limón","postre",5,4,[],"La más fácil.",
 ["limon 4 pieza","agua 6 taza","azucar 0.33 taza"],
 ["Exprime los limones.","Mezcla el jugo con el agua y el azúcar hasta que se disuelva.","Sirve con hielo."])
r("chocolate_caliente","Chocolate caliente","postre",10,1,EL,"Con espuma, como en casa de la abuela.",
 ["leche 1 taza","chocolate 1 tablilla","?canela 1 raja"],
 ["[5]Calienta la leche con el chocolate (y la canela) moviendo hasta que se disuelva.","Para la espuma, lícualo unos segundos con cuidado (tapa bien, está caliente)."])
r("cafe_olla","Café de olla","postre",15,2,E,"Con canela, perfecto para desvelarse.",
 ["cafe 3 cda","agua 2 taza","canela 1 raja","azucar 2 cda"],
 ["[5]Hierve el agua con la canela y el azúcar.","Apaga, agrega el café y tapa.","[5]Deja reposar y cuela."])
r("licuado_fresa","Licuado de fresa","postre",5,1,L,"Dulce y fresco.",
 ["fresa 1 taza","leche 1 taza","azucar 1 cda","?yogur 0.25 taza"],
 ["Lava las fresas y quítales las hojas.","Licúa todo hasta que esté suave."])
r("platanos_fritos","Plátanos fritos con crema","postre",10,1,E,"Postre de 10 minutos.",
 ["platano 1 pieza","mantequilla 1 cda","azucar 1 cdita","?crema 2 cda","?canela - una pizca"],
 ["Corta el plátano en rodajas o a lo largo.","[4]Fríelo en la mantequilla hasta que esté dorado.","Espolvorea azúcar y canela, y sirve con crema."])
r("fresas_crema","Fresas con crema","postre",10,1,[],"Clásico de cualquier antojo.",
 ["fresa 1 taza","crema 0.25 taza","azucar 1 cda","?leche 2 cda"],
 ["Lava y parte las fresas.","Mezcla la crema con el azúcar (y un chorrito de leche si está muy espesa).","Cubre las fresas con la crema."])
r("mangonada","Mango con chile y limón","postre",5,1,[],"Botana fresca.",
 ["mango 1 pieza","limon 1 pieza","sal - una pizca","?chile_serrano - al gusto"],
 ["Pela y corta el mango en cubos.","Agrega jugo de limón, sal y chile en polvo si tienes."])


# ---------- Recetas nuevas (1.1) ----------
r("huevos_divorciados","Huevos divorciados","desayuno",25,1,EL,"Dos huevos: uno con salsa roja y otro con verde.",
 ["huevo 2 pieza","tortilla_maiz 2 pieza","jitomate 1 pieza","tomate_verde 2 pieza","chile_serrano 2 pieza","cebolla 0.25 pieza","aceite 2 cda","sal - al gusto","?frijoles 0.5 taza"],
 ["[10]Hierve por separado el jitomate y los tomates verdes, cada uno con un chile.","Licúa cada uno con un poco de cebolla y sal: tendrás salsa roja y salsa verde.",
  "[4]Fríe cada salsa unos minutos en un poco de aceite.","Calienta las tortillas y fríe los huevos estrellados.","Pon cada huevo sobre una tortilla: uno con salsa roja y otro con verde. Frijoles en medio."],"Media")
r("pan_frances","Pan francés","desayuno",15,1,E,"Pan de caja dorado con canela. Dulce y rápido.",
 ["pan_caja 3 rebanada","huevo 1 pieza","leche 0.25 taza","canela - una pizca","mantequilla 1 cda","azucar 1 cda","?platano 1 pieza"],
 ["Bate el huevo con la leche y la canela en un plato hondo.","Calienta la mantequilla en un sartén a fuego medio.","Pasa cada rebanada por la mezcla, por los dos lados.","[3]Dóralas volteándolas a la mitad.","Espolvorea azúcar (y acompaña con plátano)."])
r("omelette_champinones","Omelette de champiñones y queso","desayuno",15,1,E,"Huevo esponjoso relleno.",
 ["huevo 2 pieza","champinones 0.5 taza","queso_derretir 40 g","mantequilla 1 cdita","sal - al gusto","?jamon 1 rebanada"],
 ["[4]Fríe los champiñones rebanados en la mantequilla y sácalos.","Bate los huevos con sal y viértelos en el sartén a fuego bajo.","[3]Deja que cuaje sin mover.",
  "Pon los champiñones y el queso en una mitad.","[1]Dobla el omelette y deja que el queso se derrita."])
r("huevo_salsa_verde","Huevos en salsa verde","desayuno",20,1,EL,"Huevo cocido en salsa de tomate verde.",
 ["huevo 2 pieza","tomate_verde 3 pieza","chile_serrano 1 pieza","cebolla 0.25 pieza","ajo 1 diente","aceite 1 cda","sal - al gusto","?tortilla_maiz 3 pieza"],
 ["[8]Hierve los tomates y el chile.","Licúalos con la cebolla, el ajo y sal.","[4]Fríe la salsa en el aceite.","Abre los huevos sobre la salsa, tapa la olla.","[5]Cocina a fuego bajo hasta que cuajen."])
r("burritos_huevo","Burritos de huevo con frijol","desayuno",15,1,E,"Para llevar a la escuela.",
 ["tortilla_harina 2 pieza","huevo 2 pieza","frijoles 0.5 taza","aceite 1 cdita","sal - al gusto","?queso_derretir 30 g","?chorizo 40 g"],
 ["[3]Revuelve los huevos con sal (y chorizo, si tienes).","Calienta los frijoles machacados.","Calienta las tortillas.","Unta frijoles, agrega el huevo y el queso, y enrolla."])
r("licuado_avena_manzana","Licuado de avena y manzana","desayuno",5,1,L,"Llena bastante para empezar el día.",
 ["avena 3 cda","manzana 1 pieza","leche 1 taza","azucar 1 cda","?canela - una pizca"],
 ["Lava la manzana, quítale el corazón y pártela en trozos.","Licúa todo hasta que quede suave."])
r("atole_vainilla","Atole de vainilla","desayuno",15,2,E,"Calientito para las mañanas frías.",
 ["leche 2 taza","maizena 3 cda","azucar 3 cda","canela 1 raja","?vainilla 1 cdita"],
 ["Disuelve la Maizena en media taza de leche fría.","Calienta el resto de la leche con la canela y el azúcar.","Cuando empiece a hervir, agrega la Maizena disuelta sin dejar de mover.",
  "[5]Cocina a fuego bajo moviendo hasta que espese. Agrega la vainilla."])

r("sopa_lentejas","Sopa de lentejas","comida",45,2,E,"Nutritiva, barata y rinde para varios días.",
 ["lentejas 1 taza","jitomate 1 pieza","cebolla 0.25 pieza","ajo 1 diente","zanahoria 1 pieza","agua 5 taza","aceite 1 cda","sal - al gusto","?tocino 2 rebanada","?platano 1 pieza"],
 ["Enjuaga las lentejas.","[3]Fríe la cebolla, el ajo (y el tocino picado) en el aceite.","Agrega el jitomate picado y cocina un minuto.",
  "Agrega las lentejas, la zanahoria en cubos, el agua y sal.","[35]Cocina tapado a fuego bajo hasta que las lentejas estén suaves.","En algunas casas se sirve con plátano en rodajas."])
r("sopa_coditos","Sopa de coditos","comida",25,2,EL,"Como la sopa de fideo, pero con coditos.",
 ["coditos 1 taza","jitomate 2 pieza","cebolla 0.25 pieza","ajo 1 diente","consome 2 cdita","agua 4 taza","aceite 1 cda","sal - al gusto"],
 ["[4]Dora los coditos en el aceite moviendo sin parar.","Licúa el jitomate, la cebolla y el ajo con 1 taza de agua.","Cuela lo licuado sobre los coditos.",
  "Agrega el resto del agua y el consomé.","[12]Cocina hasta que la pasta esté suave."])
r("ensalada_coditos","Ensalada de coditos","comida",20,2,E,"Fría, para fiestas o para llevar.",
 ["coditos 1 taza","jamon 3 rebanada","mayonesa 3 cda","crema 2 cda","sal - al gusto","?elote 0.5 taza","?queso_derretir 50 g","?chile_jalapeno 1 pieza"],
 ["[10]Cuece los coditos en agua con sal, escúrrelos y deja que se enfríen.","Pica el jamón (y el queso) en cuadritos.","Mezcla todo con la mayonesa, la crema y el elote.","Refrigera un rato antes de servir."])
r("frijoles_charros","Frijoles charros","comida",30,2,E,"Frijoles en caldo con tocino, salchicha y chorizo.",
 ["frijoles 2 taza","tocino 2 rebanada","salchicha 2 pieza","jitomate 1 pieza","cebolla 0.25 pieza","chile_serrano 1 pieza","cilantro 2 ramita","sal - al gusto","?chorizo 50 g"],
 ["Pica el tocino, la salchicha, el jitomate, la cebolla y el chile.","[5]Fríe el tocino (y el chorizo) en una olla.","Agrega la salchicha, la cebolla y el chile, y cocina 2 minutos.",
  "Agrega el jitomate y luego los frijoles con su caldo.","[15]Deja hervir a fuego bajo. Al final agrega cilantro picado."])
r("frijoles_refritos","Frijoles refritos","comida",15,2,E,"Para acompañar todo.",
 ["frijoles 2 taza","cebolla 0.25 pieza","aceite 2 cda","sal - al gusto","?queso_fresco 30 g"],
 ["[3]Fríe la cebolla picada en el aceite.","Agrega los frijoles con un poco de su caldo.","[8]Machácalos con un machacador o tenedor mientras se cocinan, hasta que espesen.","Sirve con queso desmoronado."])
r("arroz_blanco","Arroz blanco","comida",30,2,E,"Esponjoso, con elote o verduras.",
 ["arroz 1 taza","agua 2 taza","cebolla 0.25 pieza","ajo 1 diente","aceite 2 cda","sal - al gusto","?elote 0.25 taza","?chicharos 0.25 taza"],
 ["Enjuaga el arroz y escúrrelo.","[5]Fríelo en el aceite moviendo, sin que se dore mucho.","Agrega la cebolla y el ajo en trozos, el agua, sal y las verduras.",
  "Cuando hierva, baja el fuego al mínimo y tapa.","[18]Cocina sin destapar.","[5]Apaga y deja reposar tapado."])
r("bistec_encebollado","Bistec encebollado","comida",20,2,E,"Bistec jugoso con mucha cebolla.",
 ["bistec 300 g","cebolla 1 pieza","ajo 1 diente","aceite 1 cda","sal - al gusto","pimienta - al gusto"],
 ["Sazona los bisteces con sal, pimienta y ajo picado.","[3]Fríelos en el aceite a fuego alto por cada lado y sácalos.","[6]En el mismo sartén, cocina la cebolla en rodajas hasta que se dore.",
  "[2]Regresa la carne y mezcla con la cebolla."])
r("pollo_mexicana","Pollo a la mexicana","comida",25,2,E,"Como el bistec a la mexicana, pero con pollo.",
 ["pollo 1 pieza","jitomate 2 pieza","cebolla 0.5 pieza","chile_serrano 2 pieza","aceite 1 cda","sal - al gusto"],
 ["Corta la pechuga en tiras o cubos.","[8]Fríela en el aceite hasta que se dore.","Agrega la cebolla y el chile picados.","[8]Agrega el jitomate y sal, y cocina hasta que se forme una salsita."])
r("ejotes_huevo","Ejotes con huevo","comida",20,1,E,"Verdura con proteína, barato.",
 ["ejotes 1 taza","huevo 2 pieza","jitomate 0.5 pieza","cebolla 0.25 pieza","aceite 1 cda","sal - al gusto"],
 ["Corta los ejotes en trozos.","[8]Hiérvelos en agua con sal y escúrrelos.","[2]Fríe la cebolla y el jitomate picados.","Agrega los ejotes y los huevos batidos con sal.","[3]Revuelve hasta que el huevo se cocine."])
r("tortitas_papa","Tortitas de papa","comida",35,2,E,"Doraditas por fuera, suaves por dentro.",
 ["papa 3 pieza","queso_fresco 80 g","huevo 1 pieza","harina 3 cda","aceite 0.33 taza","sal - al gusto"],
 ["[15]Cuece las papas, pélalas y aplástalas.","Mezcla el puré con el queso desmoronado, el huevo, la harina y sal.","Forma tortitas con las manos.",
  "[6]Fríelas en el aceite caliente, volteándolas, hasta que se doren.","Escúrrelas en servilleta. Van bien con salsa verde o con lechuga."],"Media")
r("albondigas_chipotle","Albóndigas en chipotle","comida",50,3,EL,"Clásico de comida corrida.",
 ["carne_molida 400 g","huevo 1 pieza","arroz 2 cda","jitomate 3 pieza","chipotle 2 pieza","cebolla 0.5 pieza","ajo 1 diente","aceite 1 cda","sal - al gusto","pimienta - al gusto"],
 ["Mezcla la carne con el huevo, el arroz crudo, sal y pimienta.","Forma bolitas del tamaño de una nuez grande.","Licúa los jitomates, los chipotles, la cebolla y el ajo con 2 tazas de agua.",
  "[5]Fríe la salsa en el aceite en una olla.","Cuando hierva, agrega las albóndigas con cuidado.","[30]Tapa y cocina a fuego bajo hasta que estén cocidas."],"Media")
r("sopa_verduras","Sopa de verduras","comida",35,2,EL,"Ligera, para cuando quieres algo sano.",
 ["zanahoria 1 pieza","papa 1 pieza","calabacita 1 pieza","jitomate 1 pieza","cebolla 0.25 pieza","ajo 1 diente","consome 2 cdita","agua 4 taza","aceite 1 cda","sal - al gusto","?ejotes 0.5 taza","?chicharos 0.25 taza"],
 ["Pica todas las verduras en cubos.","Licúa el jitomate con la cebolla, el ajo y 1 taza de agua.","[4]Fríe lo licuado en el aceite.",
  "Agrega el resto del agua, el consomé, la zanahoria y la papa.","[12]Cocina tapado.","[8]Agrega la calabacita y las demás verduras y cocina hasta que todo esté suave."])
r("pollo_verduras","Pollo con verduras salteadas","comida",25,2,E,"Rápido y con mucho color.",
 ["pollo 1 pieza","brocoli 1 taza","zanahoria 1 pieza","cebolla 0.5 pieza","ajo 1 diente","aceite 2 cda","sal - al gusto","pimienta - al gusto","?calabacita 1 pieza"],
 ["Corta el pollo en tiras y las verduras en trozos delgados.","[8]Dora el pollo en el aceite con sal y pimienta, y sácalo.","[6]En el mismo sartén, saltea la cebolla, el ajo, la zanahoria y el brócoli a fuego alto.",
  "[3]Regresa el pollo, mezcla y sirve."])
r("chiles_rellenos","Chiles rellenos de queso","comida",50,2,E,"Para cuando tengas tiempo de lucirte.",
 ["chile_poblano 2 pieza","queso_derretir 120 g","huevo 2 pieza","harina 3 cda","aceite 0.5 taza","jitomate 2 pieza","cebolla 0.25 pieza","ajo 1 diente","sal - al gusto"],
 ["[8]Asa los chiles en la flama hasta que la piel esté negra.","[10]Mételos en una bolsa cerrada para que suden; luego pélalos y quítales las semillas con una rajita.","Rellénalos de queso.",
  "Bate las claras a punto de turrón y agrega las yemas.","Pasa los chiles por harina y luego por el huevo.","[6]Fríelos en aceite caliente hasta que se doren.","Sirve con una salsa de jitomate licuado con cebolla y ajo, hervida 5 minutos."],"Difícil")

r("sopes","Sopes","cena",40,2,E,"Masa gruesa con frijoles, crema y queso.",
 ["harina_maiz 1 taza","agua 0.75 taza","frijoles 1 taza","queso_fresco 50 g","crema 3 cda","aceite 2 cda","sal - una pizca","?lechuga 2 hoja","?pollo 0.5 pieza"],
 ["Mezcla la harina de maíz con el agua y la sal hasta tener una masa suave que no se pegue.","Forma bolitas y aplánalas en círculos gruesos (como de medio dedo).",
  "[6]Cocínalas en el sartén o comal, volteándolas.","Todavía calientes, pellizca la orilla para hacer un borde.","[2]Dóralas con un poco de aceite.","Úntales frijoles y agrega lechuga, crema, queso y salsa."],"Media")
r("tacos_papa","Tacos dorados de papa","cena",35,2,E,"Taquitos crujientes rellenos de puré de papa.",
 ["papa 2 pieza","tortilla_maiz 8 pieza","aceite 0.5 taza","sal - al gusto","?queso_fresco 40 g","?crema 2 cda","?lechuga 2 hoja"],
 ["[15]Cuece las papas, pélalas y hazlas puré con sal.","[1]Calienta las tortillas para que no se rompan.","Rellena cada tortilla con puré y enróllala.",
  "[6]Fríelos en aceite caliente hasta que estén dorados.","Sirve con lechuga, crema, queso y salsa."],"Media")
r("tostadas_frijol","Tostadas de frijol y queso","cena",10,1,E,"Cena rápida y barata.",
 ["tostadas 3 pieza","frijoles 0.5 taza","queso_fresco 40 g","?lechuga 1 hoja","?crema 2 cda","?aguacate 0.5 pieza"],
 ["Calienta los frijoles machacados.","Úntalos en las tostadas.","Agrega lechuga, crema, queso y aguacate."])
r("nachos","Nachos","cena",10,1,E,"Para ver una película o un partido.",
 ["totopos 2 taza","queso_derretir 80 g","frijoles 0.5 taza","?chile_jalapeno 1 pieza","?crema 2 cda","?jitomate 0.5 pieza"],
 ["Calienta los frijoles.","Derrite el queso en un sartén a fuego bajo con un chorrito de leche o agua, moviendo.","Pon los totopos en un plato y cúbrelos con los frijoles y el queso.","Agrega jalapeños, jitomate picado y crema."])
r("enchiladas_rojas","Enchiladas rojas","cena",35,1,EL,"Con salsa de chile guajillo y ancho.",
 ["tortilla_maiz 4 pieza","chile_guajillo 2 pieza","chile_ancho 1 pieza","ajo 1 diente","cebolla 0.25 pieza","queso_fresco 60 g","aceite 3 cda","sal - al gusto","?lechuga 2 hoja","?papa 1 pieza","?zanahoria 1 pieza"],
 ["Quita las semillas a los chiles.","[10]Remójalos en agua caliente hasta que se ablanden.","Licúalos con el ajo, la cebolla, sal y un poco del agua.","[5]Fríe la salsa en una cucharada de aceite.",
  "Pasa cada tortilla por la salsa y luego por aceite caliente unos segundos.","Rellénalas de queso y dóblalas.","Si quieres, acompaña con papa y zanahoria cocidas y doradas en el mismo sartén."],"Media")
r("pico_gallo","Pico de gallo","cena",10,2,[],"Fresco, para tacos y tostadas.",
 ["jitomate 2 pieza","cebolla 0.25 pieza","chile_serrano 1 pieza","cilantro 3 ramita","limon 1 pieza","sal - al gusto"],
 ["Pica todo en cuadritos pequeños.","Mezcla con el jugo de limón y sal."])
r("pepinos_chile","Pepinos con limón y chile","cena",5,1,[],"Botana fresca y ligera.",
 ["pepino 1 pieza","limon 1 pieza","sal - una pizca","?chile_serrano - al gusto"],
 ["Pela y corta el pepino en rodajas o bastones.","Agrega limón, sal y chile en polvo."])
r("tacos_bistec","Tacos de bistec","cena",20,2,E,"Como los de la esquina.",
 ["bistec 250 g","tortilla_maiz 8 pieza","cebolla 0.5 pieza","cilantro 3 ramita","aceite 1 cda","sal - al gusto","?limon 1 pieza","?aguacate 0.5 pieza"],
 ["Corta el bistec en cuadritos pequeños.","[8]Fríelo a fuego alto con sal hasta que se dore.","Calienta las tortillas.","Sirve la carne en las tortillas con cebolla y cilantro picados, limón y salsa."])

r("carlota_limon","Carlota de limón","postre",20,4,L,"Postre frío sin horno.",
 ["galletas_maria 1 paquete","leche_condensada 1 lata","leche_evaporada 1 lata","limon 4 pieza"],
 ["Licúa la leche condensada con la evaporada.","Con la licuadora encendida, agrega poco a poco el jugo de los limones: verás que espesa.",
  "En un recipiente, pon una capa de galletas y una de crema; repite hasta terminar con crema.","Refrigera al menos 3 horas."])
r("champurrado","Champurrado","postre",20,2,E,"Atole de chocolate espeso.",
 ["harina_maiz 0.25 taza","chocolate 1 tablilla","leche 2 taza","agua 1 taza","canela 1 raja","azucar 2 cda"],
 ["Disuelve la harina de maíz en el agua.","Calienta la leche con la canela y el chocolate hasta que se derrita.","Agrega la harina disuelta sin dejar de mover.",
  "[8]Cocina a fuego bajo moviendo hasta que espese. Agrega azúcar al gusto."])
r("agua_pepino","Agua de pepino con limón","postre",10,4,L,"Muy refrescante.",
 ["pepino 1 pieza","limon 2 pieza","agua 6 taza","azucar 0.33 taza"],
 ["Pela el pepino y pártelo en trozos.","Licúalo con 2 tazas de agua y el jugo de los limones.","Cuela si quieres, y agrega el resto del agua y el azúcar."])
r("agua_pina","Agua de piña","postre",10,4,L,"Dulce y tropical.",
 ["pina 2 taza","agua 6 taza","azucar 0.25 taza"],
 ["Licúa la piña en trozos con 2 tazas de agua.","Cuela y mezcla con el resto del agua y el azúcar.","Sirve con hielo."])
r("licuado_mango","Licuado de mango","postre",5,1,L,"Cremoso y dulce.",
 ["mango 1 pieza","leche 1 taza","azucar 1 cda"],
 ["Pela el mango y quítale el hueso.","Licúa todo hasta que esté suave."])
r("licuado_chocolate","Licuado de chocolate con plátano","postre",5,1,L,"Para el antojo de algo dulce.",
 ["leche 1 taza","chocolate 0.5 tablilla","platano 1 pieza","?avena 2 cda"],
 ["Pica el chocolate.","Licúa todo hasta que no queden trocitos."])
r("platanos_condensada","Plátanos con leche condensada","postre",5,1,[],"El postre más rápido.",
 ["platano 1 pieza","leche_condensada 2 cda","?canela - una pizca","?galletas_maria 2 pieza"],
 ["Corta el plátano en rodajas.","Báñalo con leche condensada.","Agrega canela o galleta desmoronada encima."])


# Íconos (emoji) de cada platillo
EMOJI={"huevos_mexicana":"🍳","huevos_rancheros":"🍳","chilaquiles_rojos":"🌶️","chilaquiles_verdes":"🥬","huevo_chorizo":"🍳","huevo_jamon":"🥓","papas_huevo":"🥔",
"huevos_nopales":"🌵","hot_cakes":"🥞","avena_platano":"🥣","licuado_platano":"🍌","arroz_rojo":"🍚","sopa_fideo":"🍜","tinga_pollo":"🍗","picadillo":"🥩",
"bistec_mexicana":"🥩","calabacitas_mexicana":"🥒","pollo_salsa_verde":"🍗","caldo_pollo":"🍲","enfrijoladas":"🫘","entomatadas":"🍅","rajas_crema":"🫑",
"papas_chorizo":"🥔","espagueti_rojo":"🍝","atun_mexicana":"🐟","nopales_guisados":"🌵","quesadillas":"🧀","sincronizadas":"🫓","molletes":"🥖","tostadas_tinga":"🍗",
"burritos_frijol":"🌯","enchiladas_verdes":"🌮","taquitos_dorados":"🌮","tortas_jamon":"🥪","esquites":"🌽","guacamole":"🥑","salsa_roja":"🍅","salsa_verde":"🫙",
"hotdogs":"🌭","arroz_leche":"🍚","horchata":"🥛","jamaica":"🌺","agua_limon":"🍋","chocolate_caliente":"☕","cafe_olla":"☕","licuado_fresa":"🍓",
"platanos_fritos":"🍌","fresas_crema":"🍓","mangonada":"🥭","huevos_divorciados":"🍳","pan_frances":"🍞","omelette_champinones":"🍄","huevo_salsa_verde":"🍳",
"burritos_huevo":"🌯","licuado_avena_manzana":"🍎","atole_vainilla":"🥛","sopa_lentejas":"🍲","sopa_coditos":"🍜","ensalada_coditos":"🥗","frijoles_charros":"🫘",
"frijoles_refritos":"🫘","arroz_blanco":"🍚","bistec_encebollado":"🧅","pollo_mexicana":"🍗","ejotes_huevo":"🫛","tortitas_papa":"🥔","albondigas_chipotle":"🧆",
"sopa_verduras":"🥕","pollo_verduras":"🥦","chiles_rellenos":"🫑","sopes":"🫓","tacos_papa":"🌮","tostadas_frijol":"🫘","nachos":"🧀","enchiladas_rojas":"🌶️",
"pico_gallo":"🍅","pepinos_chile":"🥒","tacos_bistec":"🌮","carlota_limon":"🍋","champurrado":"🍫","agua_pepino":"🥒","agua_pina":"🍍","licuado_mango":"🥭",
"licuado_chocolate":"🍫","platanos_condensada":"🍌"}
for x in R: x["emoji"]=EMOJI.get(x["id"],"🍽️")
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from tips import TIPS
faltan_tips=[x["id"] for x in R if x["id"] not in TIPS]
assert not faltan_tips, faltan_tips
for x in R: x["listo"], x["tip"] = TIPS[x["id"]]
data={"ingredientes":ingredientes,"recetas":R}
# validación de ids usados
for x in R:
    for i in x["ingredientes"]: assert i["id"] in ids, (x["id"],i["id"])
json.dump(data,open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','app','src','main','assets','recetario.json'),'w',encoding='utf-8'),ensure_ascii=False,indent=1)
print(len(R),"recetas,",len(ingredientes),"ingredientes")
