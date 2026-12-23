// Intenta sumar los montos de la entrada estándar. Trampa: en un .jsh, System.in no es la entrada de la terminal.
var in = new BufferedReader(new InputStreamReader(System.in));
var total = in.lines().map(String::strip).filter(s -> !s.isEmpty()).map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
System.out.println("total = " + total);
/exit
