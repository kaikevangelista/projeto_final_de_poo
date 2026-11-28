<div align="center">

# COMPILANDO O PROJETO

![Static Badge](https://img.shields.io/badge/Linguagem%20-%20white?style=plastic&label=Java%2027.0.1.0.3&labelColor=orange&color=white)
![Static Badge](https://img.shields.io/badge/SGBD%20-%20white?style=plastic&logo=sqlite&logoColor=white&label=SQLite%203.47.1&labelColor=%23003B57&color=white)

</div>

O sistema foi desenvolvido utilizando o `openjdk 27.0.1.0.3`, mas mantém compatibilidade com versões anteriores até o **Java 11 (LTS)** (versão mínima exigida por recursos como `String.isBlank()`).

## Dependências

- **JDK 11 ou superior** instalado e configurado (`javac` e `java`).
- **[Driver JDBC do SQLite](https://github.com/xerial/sqlite-jdbc)**, salvo localmente na pasta `libs/` do projeto.

## Compilando pelo terminal

A partir da pasta `src/` do projeto, execute uma chamada do compilador de Java passando como argumento `App.java` (arquivo principal do sistema, contido na pasta `src/`).

```javac App.java```

## Execução

A execução do projeto requer que o `java` conheça o caminho relativo do Driver JDBC do SQLite (passando como argumento para o parâmetro `-classpath` `".;../libs/sqlite-jdbc-3.47.1.0.jar"`, no sistema operacional Windows, ou `".:../libs/sqlite-jdbc-3.47.1.0.jar"`, nas distribuições Linux).

Exemplo de execução no terminal de um sistema operacional baseado em Linux:

```java -classpath ".:../libs/sqlite-jdbc-3.47.1.0.jar"  App.java```