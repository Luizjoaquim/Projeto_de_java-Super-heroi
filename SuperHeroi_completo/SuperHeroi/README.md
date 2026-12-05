# Cadastro de Super-Heróis

Projeto Java/Maven para cadastrar super-heróis e consultar seus poderes, armas e atributos de força e inteligência.

## Estrutura e responsabilidade das classes

- `SuperHeroi`: classe abstrata com os dados comuns (nome, indicação de superpoder e indicação de uso de armas). Define os comportamentos que uma implementação concreta deve fornecer.
- `Poderes`: implementação concreta de `SuperHeroi`. Armazena o superpoder, a arma e os níveis de força e inteligência.
- `SuperPoderes`: enum com os superpoderes permitidos. Cada constante possui um nome legível.
- `Armas`: enum com as armas/equipamentos permitidos. Cada constante possui um nome legível.
- `RegistroSuperHerois`: mantém a lista privada de heróis e concentra cadastro, busca e filtros.
- `Exceptions`: exceções específicas para erros esperados das regras de negócio. `ErroDominioException` é a classe-base das exceções do domínio.
- `Main`: demonstra o uso da aplicação e o tratamento de erros.
- `RegistroSuperHeroisTest`: testes automatizados com JUnit 5.

## Regras e validações

1. O nome é obrigatório e não pode ser vazio.
2. Não é permitido cadastrar dois heróis com nomes iguais após remover espaços externos, ignorar maiúsculas/minúsculas e normalizar acentos.
3. Força e inteligência devem ser números inteiros entre 0 e 100.
4. Se `temSuperPoder` for `true`, um valor de `SuperPoderes` é obrigatório. Se for `false`, o valor deve ser `null`.
5. Se `utilizaArmas` for `true`, um valor de `Armas` é obrigatório. Se for `false`, o valor deve ser `null`.
6. A busca por nome é parcial e não diferencia caixa nem acentuação.
7. As buscas por superpoder e arma exigem correspondência exata com a constante da enum.
8. Os filtros de força e inteligência usam igualdade exata, não faixa ou valor mínimo.
9. Consultas sem cadastro ou sem resultados lançam `SuperHeroiNaoEncontradoException`.
10. As listas retornadas não permitem alteração pelo chamador.

## Exceções

- `ErroDominioException`: classe-base das exceções de domínio.
- `DadoInvalidoException`: dados inconsistentes ao construir um herói.
- `NivelInvalidoException`: nível fora do intervalo permitido.
- `SuperHeroiNuloException`: tentativa de cadastrar referência nula.
- `SuperHeroiJaCadastradoException`: nome já cadastrado.
- `SuperHeroiNaoEncontradoException`: cadastro vazio ou consulta sem resultado.
- `NaoTemSuperPoderesException`: tentativa de obter poder de herói sem superpoder.
- `NaoUtilizaArmasException`: tentativa de obter arma de herói que não utiliza armas.

Argumentos nulos em buscas por enum e nomes vazios são rejeitados com `IllegalArgumentException`, pois representam parâmetros inválidos enviados diretamente à operação.

## Como executar

É necessário ter JDK 17 ou superior e Maven instalado.

Na raiz do projeto:

```bash
mvn clean package
```

Para executar a demonstração:

```bash
mvn -q exec:java -Dexec.mainClass="SuperHeroi.Main" -Dexec.classpathScope=compile
```

Se o plugin Exec não estiver disponível no ambiente, compile com `mvn package` e execute a classe `SuperHeroi.Main` pela IDE, configurando `target/classes` no classpath.

## Como executar os testes

```bash
mvn test
```

Os testes cobrem cadastro válido, herói nulo, duplicidade, buscas por poder/arma/nome, filtros por nível, ausência de resultados, exceção de herói sem poder, validação de níveis e proteção da lista retornada.
