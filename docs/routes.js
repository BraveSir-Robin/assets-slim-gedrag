// ============================================================
//  DE ROUTES – hier voeg je filmpjes toe of haal je ze weg.
//  Per filmpje: een naam, een korte zin en de YouTube-link.
//  De foto op de tegel wordt automatisch van YouTube gehaald.
// ============================================================
const ROUTES = [
  {
    groep: "Twente en de eigen streek",
    ritten: [
      { naam: "Hart van Twente", zin: "Boerderijen, houtwallen en beekdalen in Dinkelland", link: "https://www.youtube.com/watch?v=UrHWimFEXWs" },
      { naam: "Langs de Regge", zin: "Rustig fietsen door het Reggedal", link: "https://www.youtube.com/watch?v=ZmxO4OPTbqQ" },
      { naam: "Naar Ootmarsum", zin: "Door bos en heide in het Springendal", link: "https://www.youtube.com/watch?v=DjkEVDwbe3s" },
      { naam: "Noordoost-Twente", zin: "Heide, akkers en het Springendal", link: "https://www.youtube.com/watch?v=56e1uA-d6Oo" },
      { naam: "Bij Enter en de Regge", zin: "Knooppunten en een fietspont", link: "https://www.youtube.com/watch?v=zfJ8Jk_3ITI" },
      { naam: "Bossen bij Sibculo", zin: "Door het bos rond Sibculo en Kloosterhaar (bospaden)", link: "https://www.youtube.com/watch?v=KW_DRu-3gXU" },
      { naam: "Rondom Wierden", zin: "Door de bossen en het Lageveld (bospaden)", link: "https://www.youtube.com/watch?v=u9Aam5Mi5LQ" },
    ],
  },
  {
    groep: "Nederland",
    ritten: [
      { naam: "Molens van Kinderdijk", zin: "Door de polder naar de molens", link: "https://www.youtube.com/watch?v=y1dUs4xiNBg" },
      { naam: "De Hoge Veluwe", zin: "Bos, heide en zandverstuivingen", link: "https://www.youtube.com/watch?v=CqPiq_gajgo" },
      { naam: "Duinen van Noord-Holland", zin: "Strand, duinen en oud bos", link: "https://www.youtube.com/watch?v=d1cIGjTN6vs" },
      { naam: "De Vechtstreek", zin: "Langs de Vecht en de plassen", link: "https://www.youtube.com/watch?v=SCIE8BTJGTk" },
    ],
  },
  {
    groep: "Buitenland",
    ritten: [
      { naam: "Achensee, Oostenrijk", zin: "Langs een blauw bergmeer", link: "https://www.youtube.com/watch?v=Pzx9hk1UT1Y" },
      { naam: "Allgäu, Duitsland", zin: "Meren en bergen in Beieren", link: "https://www.youtube.com/watch?v=v30uG7yFf4g" },
      { naam: "Lago di Tenno, Italië", zin: "Naar een kasteel en een bergmeer", link: "https://www.youtube.com/watch?v=RvDXaVAROyI" },
      { naam: "Toscane, Italië", zin: "Van Florence de heuvels in", link: "https://www.youtube.com/watch?v=EZ1VAobIc2I" },
      { naam: "Noorwegen", zin: "Langs de fjorden", link: "https://www.youtube.com/watch?v=_63Zh5Yv5cg" },
    ],
  },
  {
    groep: "Steden",
    ritten: [
      { naam: "Amsterdam", zin: "Langs de grachten in de zomer", link: "https://www.youtube.com/watch?v=kLskpoOz_W8" },
      { naam: "Stavanger, Noorwegen", zin: "Door een Noorse havenstad", link: "https://www.youtube.com/watch?v=8FaBAopGLpY" },
    ],
  },
];
