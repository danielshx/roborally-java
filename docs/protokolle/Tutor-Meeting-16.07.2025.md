## 1. Beta-Test-Feedback

*   Das Feedback vom Beta-Test steht noch aus.

## 2. KI-Fortschritt & Bugs

*   Die **KI ist weitgehend fertiggestellt**, und es wurden einige kleinere Fixes vorgenommen.
*   Es gibt einen großen Bug, bei dem das Spiel gelegentlich einfach stoppt, insbesondere wenn mit der KI gespielt wird und diese nicht mehr fortfährt.
*   Ein früherer, ähnlicher Bug wurde behoben; hier war das Problem ein **fehlendes Ausrufezeichen**.
*   Der aktuelle, sehr ähnliche Bug konnte noch nicht behoben werden und gibt keine Fehlermeldung aus.
*   Dieser Bug tritt **ausschließlich im Zusammenhang mit der KI auf**.
*   Das Debugging ist schwierig, da nach 4 Sekunden ein Timeout auftritt und keine Hardbeat-Signale gesendet werden, wodurch alle Daten verloren gehen.
*   Der Bug tritt **unterschiedlich auf verschiedenen PCs** auf, was die Fehlersuche erschwert.
*   Die KI wurde verbessert: Der Algorithmus kann nun den besten Weg zum nächsten Checkpoint finden und, falls der erste Checkpoint innerhalb der Register erreichbar ist, zum zweiten Checkpoint wechseln und dessen beste Route ansteuern.
*   **JavaDoc-Strings** wurden hinzugefügt.
*   Fokus lag hauptsächlich auf Bugfixing und KI-Verbesserung.

## 3. GUI & Roboter-Auswahl

*   **Amelie hat sich intensiv mit der GUI beschäftigt, insbesondere der Roboter-Auswahl**.
*   Es gab Probleme mit der Positionierung und Skalierung der Sprites in Bezug auf das Hintergrundbild.
*   Das Problem scheint nun behoben zu sein, und die Anzeige sollte korrekt skalieren.
*   Der Zurück-Button wurde von Kai behoben.
*   Ein Timer wurde hinzugefügt.
*   Visualisierung der Startpositionen: Diese sollen gelb leuchten, wenn sie angewählt sind.

## 4. Roboter-Sprites

*   Es wurde vorgeschlagen, anstelle der aktuellen Roboter-Bilder (die auch in der Roboter-Auswahl verwendet werden) **Ansichten von oben für die Roboter im Spiel** zu verwenden. Dies soll die visuelle Darstellung verbessern.

## 5. Karten-Bugs & Refactoring
*   Es gibt ein Problem mit Karten: Wenn eine "Spamkarte" zweimal hintereinander gespielt wird, kann man nicht mehr weiterspielen. Richard hat diesen Fehler entdeckt.
*   Ähnlich wie beim KI-Bug gibt es **keine Fehlermeldung**.
*   Es müssen noch **ungenutzte Methoden in den Karten refaktorisiert und entfernt werden**.

## 6. Checkpoints, Code & Spawn-Richtung

*   Richard hat die Möglichkeit implementiert, Checkpoints nacheinander abzufahren.
*   Ein Gewinnzustand wurde implementiert, wenn der letzte Checkpoint erreicht wird.
*   Code-Refactoring, Kommentare und Logging wurden hinzugefügt.
*   Die **Spawn-Richtung wurde korrigiert**, insbesondere die Richtungsanzeige der Antenne.

## 7. Tool, Kartenelemente & Lobby-Logik

*   Fehler bei der **Anzeige von Lasern und Förderbändern** wurden behoben.
*   Bilder und Logik für Laser wurden hinzugefügt, da einige zuvor gar nicht angezeigt wurden.
*   Die Logik und Bilder für **Push Panels** wurden korrigiert/hinzugefügt, da diese zuvor nicht korrekt angezeigt wurden.
*   Die **Lobby-Logik wurde erweitert**, sodass die Lobby nach Spielende zurückgesetzt wird. Dies ermöglicht es, mehrere Spiele hintereinander zu spielen, ohne den Server neu starten zu müssen.

## 8. Allgemeiner Projektstatus

*   Der Fokus liegt aktuell auf der Behebung der größeren Bugs, die dazu führen, dass das Spiel stoppt.
*   Das Projekt ist grundsätzlich gut und "safe zusammen".
*   Der Tutor wird sich den Build ansehen, um bei den Bugs zu helfen.
*   **Das Spiel ist spielbar und funktioniert**, bis auf die gelegentlichen Abstürze. Dies ist der einzige größere Mangel, der unbedingt behoben werden muss.

## 9. Vorschläge zur Verbesserung (für die Note)

*   Kleinere Verbesserungen zur Notenoptimierung könnten sein:
    *   **Hinzufügen von Musik** (geringer Aufwand).
    *   Weitere **UI-Verbesserungen**.
    *   Entfernung der nicht benötigten Datumsabfrage.
    *   **Animationen**, z.B. das "Springen" der Roboter.
    *   Ein Upgrade-Shop mit ein bis zwei Karten (sofern er nicht komplett umgesetzt werden kann, sollte er eher entfernt werden).

## 10. Noteneinschätzung

*   Mit dem aktuellen Bug (Spiel stoppt) wird die Note erfahrungsgemäß eher im Bereich **zwei** (auf der deutschen Notenskala) liegen.
*   Wenn der Bug behoben wird, sollte die Note besser sein.
*   Die Abgabe eines funktionierenden Spiels führt in der Regel zu guten Noten.

## 11. Abgabe-Prozess

*   Bei der Abgabe wird ein Teilnehmer den Computerbildschirm teilen.
*   Es werden ein oder zwei Runden gespielt, wobei die Prüfer Anweisungen zu Karten, Maps und Spieleranzahl geben.
*   Anschließend erklärt jeder Teilnehmer reihum für **ca. 5 Minuten seine Hauptbeiträge** zum Projekt.
*   Der Prozess ist meistens zügig.

## 12. Nächste Schritte

*   Das nächste Treffen wird das letzte Tutorium sein.
*   Danach folgt die Abgabe.

---
