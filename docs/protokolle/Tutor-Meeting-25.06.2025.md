**Tutor Meeting Protokoll**

**Datum:** 25.06.2025

---

**1. Allgemeine Informationen & Termine**

* **Nächstes Treffen:** Ein weiteres Treffen wird für **Freitag um 13:00 Uhr** vorgeschlagen und vom Team bestätigt, um den Fortschritt der Protokoll-Integration der Spiellogik zu überprüfen.
* **Hinweis des Tutors:** Im Falle von zeitlichen Schwierigkeiten gibt es eine "gelbe Karte", die jedoch keinen Einfluss auf die Note hat, solange keine zweite hinzukommt.

---

**2. Fortschrittsberichte der Teammitglieder**

**2.1 Richard (Spiellogik)**

* Die Spiellogik ist fortgeschritten, aber noch nicht ganz fertig.
* Karten werden bereits ausgeteilt, und jeder Spieler erhält ein Deck.
* Ein In-Game-Thread läuft kontinuierlich, der die Spielphasen steuert und über Events auslöst.
* Nachrichten ("Records") sind bereits im Game vorbereitet und würden gesendet werden, sobald die Verknüpfung zum Server hergestellt ist. Richard hat sich beim Codieren der Spiellogik stark am Protokoll orientiert.
* Die **Roboter-Auswahl** wurde bereits in der Vorwoche implementiert.

**2.2 Amelie (GUI & Map-Anzeige)**

* Die **Skalierbarkeit der GUI** ist noch ein Problem, das behoben werden muss.
* Die GUI ist ästhetisch noch **"nicht so schön"**, aber dafür ist noch Zeit bis zum nächsten Meilenstein.
* Arbeitet aktiv daran, die GUI ästhetisch ansprechender zu gestalten und die Skalierungsprobleme zu beheben.
* Ist dabei, das **Förderband (Conveyor)** korrekt in der GUI anzuzeigen und mit den Bewegungen zu verknüpfen.
* Hat die Map-Anzeige, die von Kilian vorgebaut wurde, erheblich erweitert.

**2.3 Kilian (GUI & Protokoll-Verknüpfung)**

* Hat die Chat-Funktion so implementiert, dass der Chat verkleinert werden kann.
* Hat die **Chat-Controller** implementiert.
* Hat zusammen mit Amelie die **Map-Anzeige** umgesetzt.
* Hat im Board-Hintergrund gearbeitet, insbesondere Refactorings zur Interaktion der einzelnen Elemente.
* Die **Verknüpfung der Spiellogik mit dem Protokoll** ist noch ausstehend und muss von ihm mit dem Server vorgenommen werden.
* Die Lobby ist visuell vorhanden, verschickt aber noch keine Nachrichten.

**2.4 Daniel (Kartenimplementierung)**

* Hat sich um die Implementierung der Karten gekümmert, auf Richards Arbeit aufbauend.
* Die **simpelsten Karten**, wie Bewegungs- und Drehkarten sowie Energie-Karten, sind alle implementiert.
* Das **Collision Handling** für Bewegungskarten wurde hinzugefügt.
* Kartenbilder wurden hinzugefügt und bearbeitet.
* Diese Implementierungen sind derzeit noch **ohne Protokoll-Integration** erfolgt.

---

**3. Besprochene Punkte & Anforderungen**

**3.1 Künstliche Intelligenz (KI)**

* KIs werden in der Lobby gestartet, indem ein Client als KI spielen möchte.
* Es ist möglich, einen Client als mehrere KIs oder für jeden Client einzeln als KI zu konfigurieren.
* Die Variable `Min Player Player Flag` bestimmt die Anzahl der KIs, wenn nur mit KIs gespielt wird.
* Standardmäßig gibt es zwei KIs, es können bis zu sechs sein.
* KIs sind **automatisch "ready"**.
* Ein **kleiner Delay** für KIs ist später notwendig, wenn sie mit Spielern zusammen spielen, um zu schnelle Aktionen zu vermeiden.

**3.2 Spielstart & Rundenlogik**

* Ein "Save Game Button" ist nicht erforderlich, da das Spiel automatisch startet, sobald **zwei Spieler bereit** sind ("ready").
* Wenn drei Spieler spielen wollen, dürfen die ersten beiden sich nicht sofort als "ready" markieren oder der erste keine Map auswählen.
* Die Rundenlogik ist bereits implementiert.

**3.3 Map-Anzeige & Roboter**

* Eine **lokale Repräsentation der Map** ist bereits sichtbar, inklusive gerenderter Board Changes.
* Die Map wird basierend auf empfangenen JSON-Nachrichten generiert.
* Roboter können vom Team selbst generiert oder vom Tutor zur Verfügung gestellt werden.
* Roboter müssen keine speziellen Namen haben; ein unterschiedliches Aussehen ist ausreichend.

**3.4 Protokoll-Integration**

* Die Verknüpfung der Spiellogik und der GUI mit dem Protokoll ist ein kritischer nächster Schritt.
* Der Tutor erwartet, dass die grundlegende Integration der Spiellogik mit dem Server (Fähigkeit, eine Runde zu starten und Daten an den Client zu übergeben) **bis morgen (Donnerstag)** abgeschlossen sein könnte.

**3.5 Projektübergabe & Testen mit externen Gruppen**

* Das Team wird ein Projekt von einer anderen Gruppe erhalten und muss es **testen sowie Feedback geben**.
* Im Gegenzug muss das Team eine JAR-Datei und eine README für das eigene Projekt erstellen, die an eine andere Gruppe übergeben wird.
* **Fristen:** Die Erstellung von JAR und README soll bis **Mittwoch** erfolgen. Die Testphase (des fremden Projekts) ist von **Mittwoch bis Sonntag** angesetzt.

**4. To-Dos für den nächsten großen Test (Montag)**

* Fähigkeit, eine Runde zu starten.
* Roboter spawnen können.
* Roboter auf der Map bewegen und sich in Richtung Ziel bewegen können.
* Die Map-Repräsentation muss noch nicht perfekt sein; kleinere Mängel (z.B. fehlende Laser-Linien zwischen Start- und Endpunkten) sind akzeptabel.
* Für diesen Test wird zunächst nur die Map **"Dizzy Highway"** verwendet. Andere Maps werden später integriert.
---
Ende des Meetings