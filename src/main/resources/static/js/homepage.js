document.addEventListener("DOMContentLoaded", () => {
    const slides = document.querySelectorAll(".hero-carousel .placeholderImg");
    const badge = document.querySelector(".slide-badge");
    const prevBtn = document.querySelector(".nav-arrow.prev");
    const nextBtn = document.querySelector(".nav-arrow.next");
    const dotsContainer = document.querySelector(".carousel-dots");

    const loginBtn = document.querySelector(".btn-login");
    const signupBtn = document.querySelector(".btn-signup");
    const jelajahBtn = document.querySelector(".btn-jelajah");

    let currentIndex = 0;

    // Buat titik bawah carousel sesuai jumlah gambar
    dotsContainer.innerHTML = "";
    slides.forEach((_, index) => {
        const dot = document.createElement("span");
        dot.classList.add("dot");
        dot.addEventListener("click", () => goToSlide(index));
        dotsContainer.appendChild(dot);
    });

    const dots = document.querySelectorAll(".carousel-dots .dot");
    function goToSlide(index) {
        if (slides.length === 0) return;

        currentIndex = (index + slides.length) % slides.length;
        slides.forEach((slide, i) => {
            slide.classList.toggle("active", i === currentIndex);
        });
        dots.forEach((dot, i) => {
            dot.classList.toggle("active", i === currentIndex);
        });
        if (badge) {
            badge.textContent = `${currentIndex + 1} / ${slides.length}`;
        }
    }
    if (prevBtn) {
        prevBtn.addEventListener("click", () => goToSlide(currentIndex - 1));
    }
    if (nextBtn) {
        nextBtn.addEventListener("click", () => goToSlide(currentIndex + 1));
    }

    // Navigasi tombol halaman
    if (loginBtn) {
        loginBtn.addEventListener("click", () => {
            window.location.href = "/login";
        });
    }
    if (signupBtn) {
        signupBtn.addEventListener("click", () => {
            window.location.href = "/register";
        });
    }
    if (jelajahBtn) {
        jelajahBtn.addEventListener("click", () => {
            window.location.href = "/login";
        });
    }
    goToSlide(0);
});

homepage.js
