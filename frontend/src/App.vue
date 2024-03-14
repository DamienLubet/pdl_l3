<script setup lang="ts">
</script>

<template>
  <div class="app">
    <nav >
      <ul>
        <li>
          <router-link to="/">Home</router-link>
        </li>
        <li>
        <router-link to="/upload">Upload</router-link>
        </li>
        <li>
          <router-link to="/carousel">Carousel</router-link>
        </li>
      </ul>
    </nav>

    <div id="contentContainer">
      <router-view />
    </div>
  </div>
</template>

<style>
body {
background: rgb(238,174,202);
background: radial-gradient(circle, rgba(238,174,202,1) 0%, rgba(148,187,233,1) 100%);
margin: 0;
padding: 0;
}

.app {
  text-align: center;
  font-family: Arial, Helvetica, sans-serif;
  color: #2c3e50;  
  display: flex;
  flex-direction: column;
  align-items: center;
}

#contentContainer {
  display: flex;
  height: 90vh;
  margin-top: 5vh;
  flex-direction: column;
  align-items: center;
  justify-content: start;
  margin-bottom: 2vh;
}

.app ul {
  list-style-type: none;
  margin: 0;
  padding: 0;
  margin-top: 1vh;
  width: 30vw;
  height: 5vh;
  overflow: hidden;
background: rgba( 255, 255, 255, 0.25 );
    box-shadow: 0 8px 32px 0 rgba( 31, 38, 135, 0.37 );

    backdrop-filter: blur( 4px );
    -webkit-backdrop-filter: blur( 4px );
    border-radius: 10px;
    border: 1px solid rgba( 255, 255, 255, 0.18 );
    display: flex;
    align-items: center;
  justify-content: space-around; /* Centrer les éléments de la liste horizontalement */
}


li a {
display: block;
color: black;
font-weight: bold;
font-size: 120%;
text-align: center;
padding: 14px 16px;
text-decoration: none;
transition-duration: 0.3s;
}
li a:hover {
  transform: scale(90%);
}

.error {
color: red;
font-weight: bold;
list-style-type: none;
margin-top: 1em;
}
</style>