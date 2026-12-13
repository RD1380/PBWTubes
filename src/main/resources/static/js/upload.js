//untuk dropdown tags
const uploadForm = document.querySelector(".upload-card");
const clientError = document.getElementById("client-error");
const captionInput = document.querySelector('textarea[name="caption"]');
const charCount = document.querySelector(".char-count");
const inpFile = document.getElementById("inpFile");
const previewImage = document.querySelector(".image-preview");
const previewDefault = document.querySelector(".default-image");
const previewWrapper = document.querySelector(".preview-image");

//popup berhasil upload 
const submitBtn = document.querySelector(".btn.btn-primary");
const closeBtn = document.querySelector(".closePopup");
const popup = document.querySelector(".popup-success");

function showError(message) {
    if (clientError) {
        clientError.textContent = message;
        clientError.style.display = "block";
    }
}

function clearError() {
    if (clientError) {
        clientError.textContent = "";
        clientError.style.display = "none";
    }
}

function resetPreview() {
    if (previewDefault && previewWrapper && previewImage) {
        previewDefault.style.display = "flex";
        previewWrapper.style.display = "none";
        previewImage.src = "";
    }
}

//count 120
if (captionInput && charCount) {
    charCount.textContent = `${captionInput.value.length}/120`;
    captionInput.addEventListener("input", () => {
        charCount.textContent = `${captionInput.value.length}/120`;
    });
}

//validasi input
if (uploadForm) {
    uploadForm.addEventListener("submit", (event) => {
        clearError();

        const file = inpFile && inpFile.files[0];
        if (!file) {
            event.preventDefault();
            showError("Gambar wajib dipilih.");
            return;
        }

        const allowedTypes = ["image/jpeg", "image/png"];
        if (!allowedTypes.includes(file.type)) {
            event.preventDefault();
            showError("Format gambar harus JPG atau PNG.");
            return;
        }

        const maxSize = 2 * 1024 * 1024; // 2 MB
        if (file.size > maxSize) {
            event.preventDefault();
            showError("Ukuran gambar maksimal 2 MB.");
            return;
        }
        if (!captionInput || captionInput.value.trim().length === 0) {
            event.preventDefault();
            showError("Deskripsi tidak boleh kosong.");
            return;
        }

        const checkedTags = document.querySelectorAll('input[name="tags"]:checked');
        if (checkedTags.length === 0) {
            event.preventDefault();
            showError("Pilih minimal satu tag.");
            return;
        }

        event.preventDefault();

        fetch(uploadForm.action, { method: "POST", body: new FormData(uploadForm) })
            .then((res) => res.text().then((text) => ({ res, text })))
            .then(({ res, text }) => {
                if (res.redirected || res.status === 401) {
                    showError("Silakan login terlebih dahulu.");
                    return;
                }
                if (!res.ok) {
                    showError(text || "Gagal mengunggah gambar.");
                    return;
                }
                if (popup) {
                    popup.classList.add("open");
                }
                uploadForm.reset();
                resetPreview();
                if (charCount) {
                    charCount.textContent = "0/120";
                }
            })
            .catch(() => showError("Gagal mengunggah gambar."));
    });
}

if (closeBtn && popup) {
    closeBtn.addEventListener("click", () => {
        popup.classList.remove("open");
    });
}

//preview image
if (inpFile) {
    inpFile.addEventListener("change", function () {
        const file = this.files[0];
        clearError();

        if (file) {
            const allowedTypes = ["image/jpeg", "image/png"];
            const maxSize = 2 * 1024 * 1024; // 2 MB
            if (!allowedTypes.includes(file.type)) {
                showError("Format gambar harus JPG atau PNG.");
                this.value = "";
                resetPreview();
                return;
            }
            if (file.size > maxSize) {
                showError("Ukuran gambar maksimal 2 MB.");
                this.value = "";
                resetPreview();
                return;
            }

            const reader = new FileReader();
            reader.addEventListener("load", function () {
                previewImage.src = this.result;
                previewDefault.style.display = "none";
                previewWrapper.style.display = "flex";
            });
            reader.readAsDataURL(file);
        } else {
            resetPreview();
        }
    });
}
