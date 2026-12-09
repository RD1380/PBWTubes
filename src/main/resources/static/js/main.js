document.querySelectorAll('.pic-thumb').forEach((thumb) => {
    thumb.addEventListener('mouseenter', () => {
        thumb.classList.add('hover');
    });

    thumb.addEventListener('mouseleave', () => {
        thumb.classList.remove('hover');
    });
});

//like
const btnHeart = document.querySelector('.btn-heart');

//upload
const caption = document.querySelector('textarea[name="caption"]');
const counter = document.querySelector('.char-count');

function updateCount() {
    counter.textContent = caption.value.length + '/120';
}

caption.addEventListener('input', updateCount);
updateCount();
