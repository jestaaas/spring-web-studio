// Получаем CSRF данные из глобальных переменных, которые должны быть установлены в HTML
const csrfToken = window.SERVICE_FORM_CONFIG?.csrfToken || "";
const csrfHeader = window.SERVICE_FORM_CONFIG?.csrfHeader || "X-CSRF-TOKEN";

// Инициализация TinyMCE
function initializeTinyMCE() {
  tinymce.init({
    selector: ".tinymce",
    height: 400,
    menubar: false,
    statusbar: false,
    plugins: [
      "advlist",
      "autolink",
      "lists",
      "link",
      "image",
      "anchor",
      "searchreplace",
      "visualblocks",
      "insertdatetime",
      "media",
      "table",
      "wordcount",
      "resize",
    ],
    toolbar:
      "undo redo | blocks | " +
      "bold italic underline |" +
      "bullist numlist outdent indent | " +
      "link image | removeformat",
    content_style:
      "body { font-family: Arial, sans-serif; font-size: 14px; } .mce-content-body img { display: block; max-width: 100%; height: auto; margin: 1em 0 auto; }",
    block_formats: "Paragraph=p; Heading 3=h3; Heading 4=h4",
    skin: "oxide",
    content_css: "default",
    branding: false,
    promotion: false,
    images_upload_url: "/admin/upload-image", // URL для загрузки изображений
    automatic_uploads: true,
    convert_urls: false,
    images_reuse_filename: true,

    // Добавляем базовый URL для изображений внутри редактора
    relative_urls: false,
    document_base_url: window.location.origin + "/",

    // Настроим обработчик загрузки изображений
    images_upload_handler: function (blobInfo, progress) {
      return new Promise((resolve, reject) => {
        const xhr = new XMLHttpRequest();
        xhr.withCredentials = false;
        xhr.open("POST", "/admin/upload-image");

        // Добавляем CSRF-токен если он есть
        if (csrfToken) {
          xhr.setRequestHeader(csrfHeader, csrfToken);
        }

        xhr.upload.onprogress = function (e) {
          progress((e.loaded / e.total) * 100);
        };

        xhr.onload = function () {
          if (xhr.status === 403) {
            reject({ message: "Ошибка доступа к HTTP", remove: true });
            return;
          }

          if (xhr.status < 200 || xhr.status >= 300) {
            reject("Ошибка HTTP: " + xhr.status);
            return;
          }

          try {
            const json = JSON.parse(xhr.responseText);

            if (!json || typeof json.location != "string") {
              reject("Неверный ответ от сервера");
              return;
            }

            // Добавляем полный URL, если необходимо
            let imageUrl = json.location;
            if (imageUrl.startsWith("/")) {
              // Добавляем базовый URL сайта к относительному пути
              imageUrl = window.location.origin + imageUrl;
            }

            // Проверяем доступность изображения
            const img = new Image();
            img.onload = function () {
              resolve(json.location); // Возвращаем оригинальный URL для сохранения
            };
            img.onerror = function () {
              console.warn("Изображение не загружается: " + imageUrl);
              resolve(json.location); // Всё равно пробуем использовать URL
            };
            img.src = imageUrl;
          } catch (e) {
            reject("Неверный формат ответа от сервера: " + e.message);
          }
        };

        xhr.onerror = function () {
          reject("Ошибка при загрузке изображения");
        };

        const formData = new FormData();
        formData.append("file", blobInfo.blob(), blobInfo.filename());

        xhr.send(formData);
      });
    },

    image_dimensions: false,
    image_advtab: false,
    image_caption: false,
    object_resizing: "img",
    color_map: [
      "#FE7743",
      "Оранжевый",
      "#e66a3b",
      "Темно-оранжевый",
      "#ffffff",
      "Белый",
      "#f3f4f6",
      "Светло-серый",
    ],

    setup: function (editor) {
      editor.on("init", function () {
        editor.getContainer().style.borderRadius = "0.375rem";
      });

      // Сброс форматирования при нажатии Enter
      editor.on("keydown", function (e) {
        if (e.keyCode === 13) {
          setTimeout(function () {
            editor.formatter.apply("p");
            editor.formatter.remove("bold");
            editor.formatter.remove("italic");
            editor.formatter.remove("underline");
          }, 0);
        }
      });
    },

    image_class_list: [{ title: "Полная ширина", value: "block-image" }],
    extended_valid_elements: "img[class|src|alt|title|width|height|style]",
    forced_root_block: "p",

    file_picker_callback: function (callback, value, meta) {
      if (meta.filetype === "image") {
        var input = document.createElement("input");
        input.setAttribute("type", "file");
        input.setAttribute("accept", "image/*");
        input.onchange = function () {
          var file = this.files[0];

          // Создаем FormData и отправляем запрос
          var formData = new FormData();
          formData.append("file", file);

          var xhr = new XMLHttpRequest();
          xhr.open("POST", "/admin/upload-image", true);
          if (csrfToken) {
            xhr.setRequestHeader(csrfHeader, csrfToken);
          }

          // Показываем индикатор загрузки
          var progressBarContainer;
          if (document.body) {
            progressBarContainer = document.createElement("div");
            progressBarContainer.style.cssText = `
              position: fixed;
              top: 0;
              left: 0;
              width: 100%;
              height: 100%;
              background-color: rgba(0, 0, 0, 0.5);
              display: flex;
              justify-content: center;
              align-items: center;
              z-index: 9999;
            `;
            var progressBar = document.createElement("div");
            progressBar.style.cssText = `
              width: 200px;
              height: 10px;
              background-color: #f3f3f3;
              border-radius: 5px;
              overflow: hidden;
            `;
            var progressBarFill = document.createElement("div");
            progressBarFill.style.cssText = `
              width: 0%;
              height: 100%;
              background-color: #fe7743;
              border-radius: 5px;
              transition: width 0.1s ease-in-out;
            `;
            progressBar.appendChild(progressBarFill);
            progressBarContainer.appendChild(progressBar);
            document.body.appendChild(progressBarContainer);

            xhr.upload.onprogress = function (e) {
              if (e.lengthComputable) {
                var percentComplete = (e.loaded / e.total) * 100;
                progressBarFill.style.width = percentComplete + "%";
              }
            };
          }

          xhr.onload = function () {
            // Удаляем индикатор загрузки
            if (
              document.body &&
              progressBarContainer &&
              progressBarContainer.parentNode === document.body
            ) {
              document.body.removeChild(progressBarContainer);
            }

            if (xhr.status === 200) {
              try {
                var json = JSON.parse(xhr.responseText);

                // Предзагрузка изображения, чтобы убедиться, что оно доступно
                var img = new Image();
                img.onload = function () {
                  // Изображение загружено успешно
                  callback(json.location, {
                    alt: file.name,
                    style:
                      "display: block; max-width: 100%; height: auto; margin: 1em 0;",
                  });
                };

                img.onerror = function () {
                  // Проблема с загрузкой изображения, попробуем использовать полный URL
                  console.warn(
                    "Проблема с загрузкой изображения, пробуем полный URL"
                  );
                  var fullUrl = window.location.origin + json.location;
                  callback(fullUrl, {
                    alt: file.name,
                    style:
                      "display: block; max-width: 100%; height: auto; margin: 1em 0;",
                  });

                  // Отображаем уведомление пользователю
                  alert(
                    "Внимание: Изображение будет использовать полный URL для отображения в редакторе, но может корректно отображаться на итоговой странице."
                  );
                };

                // Пробуем загрузить изображение
                if (json.location.startsWith("/")) {
                  img.src = window.location.origin + json.location;
                } else {
                  img.src = json.location;
                }
              } catch (e) {
                console.error("Ошибка парсинга ответа:", e);
                alert("Произошла ошибка при обработке ответа сервера");
              }
            } else {
              alert("Ошибка загрузки: " + xhr.status);
            }
          };

          xhr.onerror = function () {
            // Удаляем индикатор загрузки
            if (
              document.body &&
              progressBarContainer &&
              progressBarContainer.parentNode === document.body
            ) {
              document.body.removeChild(progressBarContainer);
            }
            alert("Произошла ошибка при загрузке файла");
          };

          xhr.send(formData);
        };
        input.click();
      }
    },
  });
}

// Инициализация после загрузки DOM
document.addEventListener("DOMContentLoaded", function () {
  // Ждем загрузки TinyMCE, если он еще не загружен
  if (typeof tinymce !== "undefined") {
    initializeTinyMCE();
  } else {
    // Если TinyMCE еще не загружен, ждем его
    const checkTinyMCE = setInterval(() => {
      if (typeof tinymce !== "undefined") {
        clearInterval(checkTinyMCE);
        initializeTinyMCE();
      }
    }, 100);
  }
});
