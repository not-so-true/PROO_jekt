# PROO_JEKT 

Opis projektu zawarty został w pliku dokumentacja_koncowa.pdf.

## Wymagania

- JDK 17 
- OpenCV 4.11.0

## Uruchomienie

1. Windows:

- Wszystkie potrzebne pliki znajdują się w katalogu projektu.
- Program uruchomić otwierając plik PHOTO_EDITOR_3000.bat
  lub poprzez kompilator VS Code, do którego przygotowane  
  zostały pliki konfiguracyjne.
  
2. Linux

Niestety system ten sprawiał wiele problemów z kompilacją w zależności od wersji,
dlatego dostarczamy bardziej wymagającą instrukcję, która powinna być dostosowana 
do każdego środowiska Linux:

- Pobrać plik _Source_ z https://github.com/opencv/opencv/archive/refs/tags/4.11.0.zip
- Podążąć za poradnikiem https://docs.opencv.org/4.x/d7/d9f/tutorial_linux_install.html
- Skopiować zbudowany plik libopencv_4110.so do podfolderu _lib_ w folderze głównym projektu
- Program uruchomić korzystając z poniższych poleceń:

```bash
javac -d bin -cp "lib/opencv-4110.jar" src/com/*.java
java '-Djava.library.path=lib' -cp "bin;lib/opencv-4110.jar" Main