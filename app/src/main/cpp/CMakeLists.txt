cmake_minimum_required(VERSION 3.22.1)
project("animstudio")

# Por agora, criamos apenas uma biblioteca nativa básica.
# Na Fase 3, adicionaremos os ficheiros do ThorVG aqui.
add_library(animstudio SHARED native-lib.cpp)

find_library(log-lib log)
target_link_libraries(animstudio ${log-lib})