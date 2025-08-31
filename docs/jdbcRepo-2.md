# Micro-benchmarking

We arrived at `Results` (***Table 2***) via the command lines given in the `README.md` file:

```bash
./gradlew jmhJar
```

```bash
java -jar jdbcRepoMicrobench/build/libs/jdbcRepoMicrobench-jmh.jar -i 4 -wi 4 -f 1 -r 2 -w 2
```

***Results:***

| Benchmark                                               | Mode | Cnt |     Score    |   Error  | Units |
|---------------------------------------------------------|------|-----|--------------|----------|--------|
| RepositoryBench.benchBaseLineGetAllChannels             | avgt |  4  |   973,542    |  193,144 | ns/op |
| RepositoryBench.benchEntityRepositoryJdbcGetAllDishes   | avgt |  4  |   694,737    |    4,382 | ns/op |
| RepositoryBench.benchRepositoryDynamicGetAllChannels    | avgt |  4  |   606,275    |    7,464 | ns/op |
| RepositoryBench.benchRepositoryDynamicGetAllDishes      | avgt |  4  |  1674,494    |    8,986 | ns/op |
| RepositoryBench.benchRepositoryJdbcGetAllChannels       | avgt |  4  |   814,885    |   14,164 | ns/op |
| RepositoryBench.benchRepositoryReflectGetAllChannels    | avgt |  4  | 22471,142    |  108,611 | ns/op |
| RepositoryBench.benchRepositoryReflectGetAllDishes      | avgt |  4  | 34291,316    |   73,241 | ns/op |

***Tabela 2: Micro-Benchmarking Results***

### Analysis of Results

- The implementation of benchBaseLineGetAllChannels and the direct JDBC implementation benchRepositoryJdbcGetAllChannels show good performance, with average execution times below 1000 ns/op (~973 ns/op and ~815 ns/op, respectively).
Reading entities using JDBC (benchEntityRepositoryJdbcGetAllDishes) was even more efficient (~695 ns/op), showing that an entity-specific solution can achieve optimal performance.
- The dynamic implementations (benchRepositoryDynamic series) deliver highly competitive results. benchRepositoryDynamicGetAllChannels achieved the best overall performance (~606 ns/op), even outperforming direct JDBC.
However, when handling more complex entities with associations (benchRepositoryDynamicGetAllDishes), the cost increases (~1674 ns/op), which is approximately double that of the specialized JDBC version.
- The reflection-based versions (benchRepositoryReflect series) continue to show severe performance penalties.

### Conclusion
While the RepositoryReflect implementation is highly generic and flexible, it introduces an excessively high performance overhead.
The dynamic solutions (RepositoryDynamic) offer a good balance between performance and logic reuse, making them suitable for scenarios where modularity is important and performance remains a relevant concern.

