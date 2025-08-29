# FakeEntityLib

A lightweight Java library for creating **fake client-side entities** in Minecraft.  
Perfect for developers who want to spawn visual entities without affecting the actual server world.  

---

## Features
- Create fake entities visible only to specific players.
- Full client-side rendering without server-side spawning.
- Lightweight and easy-to-use API.
- Compatible with common Minecraft plugin platforms.

---

## Installation

### Gradle
```gradle
repositories {
    mavenCentral()
}

dependencies {
    implementation "io.github.exo8-dev:fakeentitylib:VERSION"
}
```

### Maven
```maven
<dependency>
    <groupId>io.github.exo8-dev</groupId>
    <artifactId>fakeentitylib</artifactId>
    <version>VERSION</version>
</dependency>
```

---

## Usage Example
### Initialize the library
```java
@Override
public void onEnable() {
  FakeEntityLib.init(this);
{
```
### Spawn a fake interaction entity
```java
public FakeInteractionEntity spawnFakeInteraction(Location loc) {
    var model = FakeEntityLib.getEntityHandler().interaction(loc, entity -> {
        entity.setInteractionWidth(0.5);
        entity.setInteractionHeight(0.8);
    });
    model.spawn();
    return model;
}
```
### Detect clicks on a fake entity
```java
public class ExampleListener implements Listener {
    @EventHandler
    public void onClick(FakeInteractionClickEvent e) {
        var player = e.getPlayer();
        var entity = e.getEntity();
        var result = e.getResult();

        boolean isAttack = result == FakeInteractionClickEvent.LEFT_CLICK;
        // handle click logic here
    }
}
```

---

# Contributing
Contributions are welcome!
Feel free to open an issue or submit a pull request.
