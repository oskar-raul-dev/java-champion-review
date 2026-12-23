// Suma los montos del archivo que llega con -R-Damounts=<ruta> (por defecto, montos.txt).
var path = Path.of(System.getProperty("amounts", "montos.txt"));
var total = Files.lines(path).map(String::strip).filter(s -> !s.isEmpty()).map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
System.out.println("total = " + total);
/exit
