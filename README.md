# CoreLibBukkit

Librería utilitaria compartida para plugins **Bukkit / Spigot / Paper** de PedroJM96, diseñada para funcionar en múltiples versiones de Minecraft sin depender de **ProtocolLib**.

## Compatibilidad

| Aspecto | Soporte |
| --- | --- |
| **Artefacto Maven** | `com.pedrojm96:CoreLibBukkit:2.1.2` |
| **Bytecode objetivo** | **Java 8** (`major version: 52`) |
| **Runtime JVM** | **Java 8, 17 y 21** |
| **Servidores** | **Spigot / Paper 1.8–26.4** |
| **Estructura de fuentes** | `src/` (`<sourceDirectory>src</sourceDirectory>`) |

> Al compilar con JDK 9+, el perfil `java9-plus-release-8` activa `<release>8</release>` en `maven-compiler-plugin` para garantizar bytecode Java 8 y API estricta de Java 8.

## Módulos y utilidades principales

### `com.pedrojm96.core.effect`
- **`CoreSoundCompat`**: resolución unificada de sonidos usando `Registry.SOUNDS` (`match` → `get(NamespacedKey)` → iteración) en `1.21.3–26.4+` con alias legacy (`1.8` / `1.9–1.12` → moderno, incluidos `ZOMBIE_PIG_*` → `ENTITY_ZOMBIFIED_PIGLIN_*`) y fallback a `Sound.valueOf(...)` en `<1.21.3`. Expone `resolve(String)`, `resolve(String...)`, `exists(String)` y `random()`.
- **`CorePotionCompat`**: resolución de `PotionEffectType` vía `Registry.EFFECT` (por reflexión pública) y mapeo de alias legacy en `1.21.3–26.4+` con fallback a `getByName(...)` en versiones anteriores.
- **`CoreFirework`**: utilidad sin estado para generar fuegos artificiales (`spawn`, `spawnRandom`).
- Efectos y paquetes multiversión priorizando APIs nativas con fallback NMS legacy: `CoreActionBar`, `CoreTitles`, `CoreBossBar` (`FakeBossBar*`), `CorePlayerListHeaderFooter`, `CoreWrittenBooks` y `CoreShowHidePlayer`.

### `com.pedrojm96.core.command`
- **`CoreTabBlocker`**: fachada unificada para bloquear o filtrar autocompletado de comandos sin ProtocolLib ni lecturas YAML. Enruta automáticamente a:
  - `PlayerCommandSendEvent` / `TabCompleteEvent` + `Player#updateCommands()` en **1.13–26.4+** (aislado en `CoreModernTabBlockerListener` para evitar `NoClassDefFoundError` en legacy).
  - **`CoreLegacyTabBlocker`** en **1.8–1.12.2**.
  - Soporta modo *blacklist*/*whitelist*, bypass por OP o permiso y recargas en caliente (`updateConfig` / `reload`) sin duplicar listeners ni handlers Netty.
- **`CoreLegacyTabBlocker`**: interceptor Netty ligero basado en `io.netty.channel.ChannelDuplexHandler` para `PacketPlayInTabComplete` en **Spigot 1.8–1.12.2** (`v1_8_R1`–`v1_12_R1`). Resuelve campos NMS por tipo mediante `CoreReflection`, opera de forma thread-safe en `channel.eventLoop()`, almacena solo `UUID` y actúa como no-op seguro en **1.13–26.4+**.
- **`CoreCommands`**: registro dinámico de comandos priorizando `Server#getCommandMap()` → `CraftServer#getCommandMap()` → `SimplePluginManager#commandMap`.

### `com.pedrojm96.core.scoreboard`
- **`CoreBoard`**: motor de sidebar lateral desacoplado de YAML y sin tareas repetitivas (`BukkitTask`) internas. Almacena únicamente `UUID`, prioriza `Criteria.DUMMY` (`1.19.2–26.4+` vía reflexión pública) con fallback a `registerNewObjective(name, "dummy", displayName)` / `(name, "dummy")`, y expone `update()`, `updateTitle()`, `updateLines()`, `show()`, `destroy()` y `getPlayerUUID()`.
- **`CoreBoardLine`**: línea estática o animada respaldada por `Team`, con límite de `64` caracteres por `prefix`/`suffix` en **1.13–26.4+** y `16` en **<1.13**. Divide texto de forma segura sin cortar códigos clásicos (`§x`) ni secuencias **HEX** (`§x§R§R§G§G§B§B`, 14 caracteres).

### Clases base ampliadas (`com.pedrojm96.core`)
- **`CoreMaterial`**: helpers basados en `Tag` (`isButton`, `isTrapdoor`, `isDoor`, `isFenceGate`, `isFarmland`), `setDamage(ItemStack, int)` y `matchMaterial(String)` con alias legacy aplicados únicamente cuando `Material.matchMaterial(...)` / `valueOf(...)` devuelven `null` (p. ej. `SIGN` → `OAK_SIGN`, `GRASS` → `GRASS_BLOCK` —para hierba en `1.20.3+` use `SHORT_GRASS`—, `WATCH` → `CLOCK`, `WORKBENCH` → `CRAFTING_TABLE`, `WOOD_DOOR` → `OAK_DOOR`).
- **`CoreUtils`**: utilidades multiversión incluyendo `getMaxHealth(Player)`, `isInRadius(Location, Location, double)`, `setGameRule(World, String, boolean)` (resuelto por reflexión), texturas Mojang (`getPlayerTextureLocal` compatible con Authlib 5+ en `1.20.2+`, `getTextureFromMojang` con caché concurrente y timeouts HTTP de `5000 ms`) y `getItemInHand` / `setItemInHand`.
- **`CoreVault`**: wrapper seguro y ligero para `Economy`, `Permission` y `Chat` de Vault con helpers sobre `OfflinePlayer` (`getBalance`, `setBalance`, `deposit`, `withdraw`) y `getPrimaryGroup(Player)`. Todas las referencias a `net.milkbowl.vault.*` están aisladas en `CoreVaultBridge` para evitar `NoClassDefFoundError` si Vault no está instalado.
- **`CoreVersion` y `CoreReflection`**: soporte de versiones `1.5–26.4+` (`parseVersion`, `esMayor` / `esMayorr`), manejo de paquetes CraftBukkit sin versión (`org.bukkit.craftbukkit` en Paper `1.20.5+` / `26.4`), `InventoryView#getTitle()` sin `setAccessible(true)` y protección de `Field#modifiers` en Java 17/21.

### Otros paquetes
- **`com.pedrojm96.core.inventory` / `.menu`**: `CoreItem`, `CoreItemMaker` (`PlayerProfile` / `setOwnerProfile` en `1.18.1+` con fallback `GameProfile` en `<1.18.1`), `CoreNBTAttribute` (`HIDE_ADDITIONAL_TOOLTIP` / `UNBREAKING` con fallback legacy), `MojangTexture`, `CoreMenu` y `CoreMenuItem`.
- **`com.pedrojm96.core.data`**: `CoreSQL`, `CoreMySQL`, `CoreSQLite` y `CoreMongoDB`.
- **`com.pedrojm96.core.libraryloader`**: `CoreClassLoader`, `CoreURLClassLoader`, `CoreURLClassLoaderHelper`, `LibraryLoader` y `MavenArtifact`.

## Instalación y uso en Maven

### Compilar e instalar localmente

```bash
mvn clean install
```

Para confirmar que el artefacto generado mantiene bytecode **Java 8 (`major version: 52`)**:

```bash
javap -cp target/CoreLibBukkit-2.1.2.jar -v com.pedrojm96.core.CoreReflection | findstr "major version"
```

> **Dependencia local de `SuperStats`:** `com.pedrojm96:SuperStats:3.0.3` se declara con `<scope>provided</scope>`. Debe estar instalada en `~/.m2` (p. ej. con `mvn install:install-file -Dfile=SuperStats-3.0.3-shaded.jar -DgroupId=com.pedrojm96 -DartifactId=SuperStats -Dversion=3.0.3 -Dpackaging=jar -DgeneratePom=true` para evitar la dependencia circular embebida en su `pom.xml`).

### Dependencia en tu plugin

```xml
<dependency>
    <groupId>com.pedrojm96</groupId>
    <artifactId>CoreLibBukkit</artifactId>
    <version>2.1.2</version>
    <scope>provided</scope>
</dependency>
```

Si tu plugin empaqueta la librería con `maven-shade-plugin`, se recomienda relocalizar el paquete para evitar colisiones con otros plugins:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.5.0</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals>
                <goal>shade</goal>
            </goals>
            <configuration>
                <relocations>
                    <relocation>
                        <pattern>com.pedrojm96.core</pattern>
                        <shadedPattern>tu.paquete.core</shadedPattern>
                    </relocation>
                </relocations>
            </configuration>
        </execution>
    </executions>
</plugin>
```

## Notas de compatibilidad

- **`GameRule` en Paper 26.4:** `CoreUtils.setGameRule(World, String, boolean)` resuelve `org.bukkit.GameRule`, `getByName(String)`, `getType()` y `World#setGameRule(GameRule, Object)` mediante reflexión pública para evitar `IncompatibleClassChangeError` cuando `GameRule` cambia entre `class` e `interface` respecto a la API de compilación. Mantiene fallback legacy a `world.setGameRuleValue(...)`.
- **`CoreSound` obsoleto (`@Deprecated`):** la clase `CoreSound` y sus métodos `load()` / `play(Player)` se conservan íntegros por compatibilidad binaria, pero delegan internamente en **`CoreSoundCompat.resolve(...)`**. Se recomienda migrar el código nuevo a `CoreSoundCompat`.
- **`VaultAPI` y Netty (`provided`):** tanto `VaultAPI` como `io.netty:netty-transport` se mantienen en `<scope>provided</scope>` para no empaquetar librerías del servidor ni provocar conflictos en runtime.
- **Gestión de memoria:** las colecciones y tareas persistentes (`CoreActionBar`, `CoreBossBar`, `CoreTabBlocker`, `CoreLegacyTabBlocker`, `CoreBoard`, `CoreBoardLine`, `MojangTexture`, `CheckForUpdatesPlayerRun`) almacenan `UUID` en lugar de referencias fuertes a `Player` y exponen métodos de limpieza para `PlayerQuitEvent` y `onDisable()`.
