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

//overlay
const overlay = document.getElementById('delete');

if (overlay) {
    const deleteId = document.getElementById('delete-id');

    document.querySelectorAll('.btn-delete').forEach((btn) => {
        btn.addEventListener('click', () => {
            deleteId.value = btn.dataset.id;
            overlay.classList.add('show');
        });
    });

    document.getElementById('cancel-delete').addEventListener('click', () => {
        overlay.classList.remove('show');
    });
}

//upload
const caption = document.querySelector('textarea[name="caption"]');
const counter = document.querySelector('.char-count');

if (caption && counter) {
    function updateCount() {
        counter.textContent = caption.value.length + '/120';
    }

    caption.addEventListener('input', updateCount);
    updateCount();
}