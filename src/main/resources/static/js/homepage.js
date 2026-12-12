document.addEventListener("DOMContentLoaded", () => {
    const carousel = document.querySelector(".hero-carousel");
    const slides = document.querySelectorAll(".hero-carousel .placeholderImg");
    const badge = document.querySelector(".slide-badge");
    const prevBtn = document.querySelector(".nav-arrow.prev");
    const nextBtn = document.querySelector(".nav-arrow.next");
    const dotsContainer = document.querySelector(".carousel-dots");

    // Tombol navigasi halaman
    const loginBtn = document.querySelector(".btn-login");
    const signupBtn = document.querySelector(".btn-signup");
    const jelajahBtn = document.querySelector(".btn-jelajah");
    const aboutSection = document.querySelector(".about-us");

    let currentIndex = 0;
    const totalSlides = slides.length;
    let autoSlideInterval;

    // 1. Sinkronkan jumlah dots dengan jumlah gambar (4 gambar = 4 dots)
    dotsContainer.innerHTML = "";
    slides.forEach((_, index) => {
        const dot = document.createElement("span");
        dot.classList.add("dot");
        if (index === 0) dot.classList.add("active");
        dot.addEventListener("click", () => {
            goToSlide(index);
            resetAutoSlide();
        });
        dotsContainer.appendChild(dot);
    });

    const dots = document.querySelectorAll(".carousel-dots .dot");

    // 2. Fungsi utama perpindahan slide
    function goToSlide(index) {
        if (index < 0) {
            currentIndex = totalSlides - 1;
        } else if (index >= totalSlides) {
            currentIndex = 0;
        } else {
            currentIndex = index;
        }

        // Update gambar aktif
        slides.forEach((slide, i) => {
            slide.classList.toggle("active", i === currentIndex);
        });

        // Update dot aktif
        dots.forEach((dot, i) => {
            dot.classList.toggle("active", i === currentIndex);
        });

        // Update badge teks (contoh: 1 / 4)
        badge.textContent = `${currentIndex + 1} / ${totalSlides}`;
    }

    // 3. Event tombol panah kiri & kanan
    prevBtn.addEventListener("click", () => {
        goToSlide(currentIndex - 1);
        resetAutoSlide();
    });

    nextBtn.addEventListener("click", () => {
        goToSlide(currentIndex + 1);
        resetAutoSlide();
    });

    // 4. Navigasi menggunakan tombol panah keyboard (Kiri / Kanan)
    document.addEventListener("keydown", (e) => {
        if (e.key === "ArrowLeft") {
            goToSlide(currentIndex - 1);
            resetAutoSlide();
        } else if (e.key === "ArrowRight") {
            goToSlide(currentIndex + 1);
            resetAutoSlide();
        }
    });

    function resetAutoSlide() {
        clearInterval(autoSlideInterval);
        startAutoSlide();
    }

    carousel.addEventListener("mouseenter", () => clearInterval(autoSlideInterval));
    carousel.addEventListener("mouseleave", startAutoSlide);

    // 6. Interaksi tombol halaman (sesuaikan path URL dengan struktur folder project-mu)
    if (loginBtn) {
        loginBtn.addEventListener("click", () => {
            window.location.href = "../Login/login.html";
        });
    }

    if (signupBtn) {
        signupBtn.addEventListener("click", () => {
            window.location.href = "../Signup/signup.html";
        });
    }

    if (jelajahBtn) {
        jelajahBtn.addEventListener("click", () => {
            // Jika sudah ada halaman explore/galeri, ganti dengan window.location.href
            aboutSection.scrollIntoView({ behavior: "smooth" });
        });
    }

    // Inisialisasi slide pertama
    goToSlide(0);
    startAutoSlide();
});