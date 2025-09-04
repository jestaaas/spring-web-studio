function initMobileMenu() {
  const mobileMenuButton = document.getElementById("mobile-menu-button");
  const closeMenuButton = document.getElementById("close-menu-button");
  const mobileMenu = document.getElementById("mobile-menu");

  if (mobileMenuButton && closeMenuButton && mobileMenu) {
    mobileMenuButton.addEventListener("click", function () {
      mobileMenu.classList.remove("hidden");
      document.body.style.overflow = "hidden";
    });

    closeMenuButton.addEventListener("click", function () {
      mobileMenu.classList.add("hidden");
      document.body.style.overflow = "";
    });
  }
}

document.addEventListener("DOMContentLoaded", initMobileMenu);