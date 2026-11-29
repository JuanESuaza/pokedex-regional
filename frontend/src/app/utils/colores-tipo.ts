/**
 * Colores oficiales de cada tipo de Pokémon, usando el identificador
 * en inglés que viene de la base de datos (fire, water, grass...).
 */
const COLORES_TIPO: Record<string, string> = {
  normal: '#9fa19f',
  fighting: '#ff8000',
  flying: '#81b9ef',
  poison: '#9141cb',
  ground: '#915121',
  rock: '#afa981',
  bug: '#91a119',
  ghost: '#704170',
  steel: '#60a1b8',
  fire: '#e62829',
  water: '#2980ef',
  grass: '#3fa129',
  electric: '#fac000',
  psychic: '#ef4179',
  ice: '#3dcef3',
  dragon: '#5060e1',
  dark: '#624d4e',
  fairy: '#ef70ef',
  stellar: '#40b5a5',
};

/** Devuelve el color de un tipo (gris si no lo conoce). */
export function colorTipo(identificador: string | undefined | null): string {
  return (identificador && COLORES_TIPO[identificador]) || '#9fa19f';
}

/** Formatea el número nacional como en los juegos: 25 → #0025 */
export function formatearNumero(numero: number): string {
  return '#' + String(numero).padStart(4, '0');
}
