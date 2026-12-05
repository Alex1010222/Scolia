import nu.pattern.OpenCV
import org.opencv.core.*
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.imgproc.Imgproc

fun main() {
    OpenCV.loadLocally()
    val leer = Imgcodecs.imread("board_leer.jpg")
    val pfeil = Imgcodecs.imread("board_pfeil.jpg")

    // 1. Graustufen + leicht weichzeichnen
    val a = Mat(); val b = Mat()
    Imgproc.cvtColor(leer, a, Imgproc.COLOR_BGR2GRAY)
    Imgproc.cvtColor(pfeil, b, Imgproc.COLOR_BGR2GRAY)
    Imgproc.GaussianBlur(a, a, Size(5.0, 5.0), 0.0)
    Imgproc.GaussianBlur(b, b, Size(5.0, 5.0), 0.0)

    // 2. Unterschied berechnen
    val diff = Mat()
    Core.absdiff(a, b, diff)
    Imgcodecs.imwrite("diff.jpg", diff)          // zum Anschauen

    // 3. Schwarz/Weiß-Maske
    val maske = Mat()
    Imgproc.threshold(diff, maske, 40.0, 255.0, Imgproc.THRESH_BINARY)

    // 4. Kleine Störungen entfernen
    val kern = Imgproc.getStructuringElement(Imgproc.MORPH_ELLIPSE, Size(5.0, 5.0))
    Imgproc.morphologyEx(maske, maske, Imgproc.MORPH_OPEN, kern)

    // 5. Konturen finden, die größte ist der Pfeil
    val konturen = ArrayList<MatOfPoint>()
    Imgproc.findContours(maske, konturen, Mat(), Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)
    val pfeilKontur = konturen.maxByOrNull { Imgproc.contourArea(it) }
    if (pfeilKontur == null) {
        println("Kein Pfeil gefunden")
        return
    }

    // Zur Kontrolle einzeichnen
    Imgproc.drawContours(pfeil, listOf(pfeilKontur), -1, Scalar(0.0, 255.0, 0.0), 3)
    Imgcodecs.imwrite("ergebnis.jpg", pfeil)
}