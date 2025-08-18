
function openLogin() {
    let loginModal = document.getElementById("loginModal");

    // If modal is not already in the document, fetch it from login.html
    if (!loginModal) {
        fetch("/login.html")
            .then(response => response.text())
            .then(html => {
                document.body.insertAdjacentHTML("beforeend", html);
                document.getElementById("loginModal").style.display = "block";
            });
    } else {
        loginModal.style.display = "block";
    }
}

// Function to close the Login Modal
function closeLogin() {
    let loginModal = document.getElementById("loginModal");
    if (loginModal) {
        loginModal.style.display = "none";
    }
}

//here is the writing of the homeimgswiper script

let slideIndex = 0;

function showSlides() {
  let slides = document.querySelectorAll(".slide");
  slides.forEach(slide => slide.style.display = "none");

  slideIndex++;
  if (slideIndex > slides.length) { slideIndex = 1; }
  
  slides[slideIndex - 1].style.display = "block";
  setTimeout(showSlides, 6000); 
}

function changeSlide(n) {
  slideIndex += n - 1;
  showSlides();
}

showSlides();




