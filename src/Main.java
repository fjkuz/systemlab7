import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

//папки и файл со ссылками
private static final String LAB = System.getProperty("user.home") +"\\Documents\\Lab\\";
private static final String FILE = LAB +"inFile1.txt";
private static final String IMAGES = LAB +"images\\";
//ссылки на картинки
private static final String IMAGE1 = "https://i.pinimg.com/736x/ab/59/34/ab59349bf7ee7cf5b6c725d5fdb7c9d4.jpg";
private static final String IMAGE2 = "https://i.pinimg.com/736x/77/64/ca/7764ca368abc944b27d17991463ee264.jpg";
private static final String IMAGE3 = "https://i.pinimg.com/736x/f5/eb/b6/f5ebb633187a9363bd72e0393ae2f682.jpg";
// клиент для скачивания
private static final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();
// список запущенных процессов
static List<Process> processes = new ArrayList<>();

void main(String[] args) {
    System.out.println("выберите действие:");
    System.out.println(" 1 - скачать все картинки\n 2 - скачать первую картинку\n 3 - скачать вторую картинку \n 4 - скачать третью картинку\"");
    System.out.println("картинки сохранятся в:" +IMAGES);
    System.out.print("ваш выбор:");
    try {
        Scanner scanner = new Scanner(System.in);
        int choice = scanner.nextInt();
        new File(LAB).mkdirs();
        new File(IMAGES).mkdirs();
        createFile();
        System.out.println("папка с файлами: " +LAB);
        try {
            new ProcessBuilder("explorer.exe", LAB).start();
        }
        catch (IOException e) {
            System.out.println("не удалось открыть папку");
        }
        if (choice == 1) {
            downloadAll(FILE);
        }
        else if (choice == 2) {
            downloadImage(IMAGE1, "image1.jpg", "первая картинка");
            }
        else if (choice == 3) {
            downloadImage(IMAGE2, "image2.jpg", "вторая картинка");
        }
        else if (choice == 4) {
            downloadImage(IMAGE3, "image3.jpg", "третья картинка");
        }
        else {
            System.out.println("неверный выбор");
        }
    }
    catch (Exception e) {
        System.out.println("ошибка ввода: " + e.getMessage());
    }
    showInfo();
}
// создаём файл со ссылками
static void createFile() {
    File file = new File(FILE);
    if (file.exists()) {
        return;
    }
    file.getParentFile().mkdirs();
    try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
        writer.println(IMAGE1);
        writer.println(IMAGE2);
        writer.println(IMAGE3);
        System.out.println("создан файл со ссылками");
    }
    catch (IOException e) {
        System.out.println("ошибка создания файла:" +e.getMessage());
    }
}
//скачиваем все картинки из файла
static void downloadAll(String way) {
    System.out.println("\nчитаю ссылки и скачиваю картинки...");
    int count = 0;
    try (BufferedReader reader = new BufferedReader(new FileReader(way))) {
        String url;
        while ((url = reader.readLine()) != null) {
            url = url.trim();
            if (url.isEmpty()) {
                continue;
            }
            String name = "image_" + (count + 1) +".jpg";
            if (downloadImage(url, name, name)) {
                count++;
            }
        }
    }
    catch (IOException e) {
        System.out.println("ошибка чтения файла:" +e.getMessage());
    }
    System.out.println("всего скачано картинок:" +count);
}
//скачиваем одну картинку и открываем её
static boolean downloadImage(String url, String name, String title) {String path = IMAGES + name;
    try {
        System.out.println("\nскачиваю " + title +"...");
        download(url, path);

        System.out.println("скачано:" +path);
        System.out.println("размер:" + new File(path).length() +" байт");

        openImage(path, title);
        return true;
    }
    catch (IOException | InterruptedException | IllegalArgumentException e) {
        System.out.println("ошибка скачивания:" +e.getMessage());
        return false;
    }
}
//скачивание через HttpClient
static void download(String url, String file) throws IOException, InterruptedException {
    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("User-Agent", "Mozilla/5.0")
            .timeout(Duration.ofSeconds(30))
            .GET()
            .build();
    HttpResponse<byte[]> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofByteArray()
    );
    byte[] data = response.body();

    System.out.println("код ответа:" + response.statusCode());
    System.out.println("тип файла:" + response.headers()
            .firstValue("Content-Type").orElse("не указан"));
    System.out.println("размер ответа:" + data.length);

    System.out.print("первые байты файла:");

    for (int i = 0; i < Math.min(data.length, 12); i++) {
        System.out.printf(" %02X", data[i] & 0xFF);
    }
    System.out.println();
    if (response.statusCode() != 200) {
        throw new IOException("ошибка сервера: " +response.statusCode());
    }
    Files.write(Path.of(file), data);
}
//открываем картинку
    static void openImage(String path, String title) throws IOException {
    File file = new File(path);
    if (file.exists()) {
        ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "start", "", file.getAbsolutePath());
        Process process = pb.start();
        processes.add(process);

        System.out.println("открыта картинка: " +title);
        System.out.println("PID:" + process.pid());
        }
    else {
        System.out.println("файл не найден:" +path);
    }
}
//информация о процессах
static void showInfo() {
    System.out.println("\nинформация о процессах:");
    for (int i = 0; i < processes.size(); i++) {
        Process process = processes.get(i);

        System.out.println("процесс " +(i + 1));
        System.out.println("PID:" + process.pid());
        System.out.println("активен:" +process.isAlive());
        System.out.println();
    }
    ProcessHandle current = ProcessHandle.current();

    System.out.println("текущий PID:" +current.pid());
    System.out.println("активен:" +current.isAlive());
    System.out.println("дочерние процессы:" +current.children().count());
    System.out.println("информация:" +current.info());
    System.out.println("список PID процессов:");
    for (Process process : processes) {
        System.out.print(process.pid()+ "; ");
    }
}