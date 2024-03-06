<script setup lang="ts">
import { defineProps, ref} from 'vue';
import { api } from '@/http-api';

const selectedChart = ref<string>('histogram2D');
const inputNumber = ref<number>(0);

const props = defineProps<{ id: number }>()
console.log("getting id: " + props.id);
api.getImage(props.id)
.then((data: Blob) => {
const reader = new window.FileReader();
reader.readAsDataURL(data);
reader.onload = () => {
const imgElt = document.getElementById("imgOptions-" + props.id);
if (imgElt !== null && reader.result as string) {
console.log(reader.result)
imgElt.setAttribute("src", (reader.result as string));

}
};
})
.catch(e => {
console.log(e.message);
});

</script>

<template>
<div style="display: flex; flex-direction: column; align-items: center; justify-content: center">
<!-- image en gros -->
<img style="width: 40vw; height: 20vw; border-radius: 10px; " :id="'imgOptions-' + id">
<div style="width: 40vw; display:flex; flex-direction: row; justify-content: space-between; align-items: center">
<div>
<p style="color: white;">Image n° {{ props.id }}</p>
</div>
<div>
<button>Supprimer</button>
<button>Enregistrer</button>
</div>


</div>
<!-- bouton pour supprimer l'image -->
<!-- bouton pour enregistrer l'image -->
<!-- metadata de l'image -->

<!-- images similaires -->
<div class="flex-container">
    <!-- Barre de sélection d'options -->
    <div class="input-group">
      <label for="chartType">Choisir le type de graphique :</label>
      <select v-model="selectedChart" id="chartType">
        <option value="histogram2D">Histogramme 2D</option>
        <option value="histogram3D">Histogramme 3D</option>
      </select>
    </div>

    <!-- Barre pour saisir un nombre -->
    <div class="input-group">
      <label for="inputNumber">Entrer un nombre :</label>
      <input type="number" v-model="inputNumber" id="inputNumber" min="0">
    </div>
  </div>
</div>

</template>

<style scoped>
  .flex-container {
    display: flex;
    justify-content: space-between;
  }

  .input-group {
    flex: 1;
    margin-right: 10px; /* Espace entre les deux groupes d'entrées */
  }
</style>