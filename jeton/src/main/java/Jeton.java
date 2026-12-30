public class Jeton {

    private int numero;
    private boolean disponible;

    public Jeton(int numero) {
        this.numero = numero;
        this.disponible = true;
    }

    public int getNumero() {
        return numero;
    }

    public boolean estDisponible() {
        return disponible;
    }

    public void utiliser() {
        disponible = false;
    }

    public void liberer() {
        disponible = true;
    }
    public boolean estValide() {
        return numero > 0;
    }
    public void invalider() {
        numero = 0;
        disponible = false;
    }
}