<template>
  <section
    class="mascot-stage"
    :class="{ 'is-private': isPrivacyMode }"
    aria-label="登录页几何小人插画"
  >
    <div class="soft-grid"></div>

    <div class="mini-copy">
      <span>Blog Studio</span>
      <strong>欢迎回到你的创作空间</strong>
    </div>

    <div class="character-scene">
      <article
        v-for="friend in friends"
        :key="friend.name"
        class="blob-friend"
        :class="[`blob-${friend.name}`]"
      >
        <div class="blob-face">
          <span v-for="eye in ['left', 'right']" :key="eye" :ref="setEyeRef" class="blob-eye">
            <span class="blob-pupil"></span>
          </span>
        </div>
        <span class="blob-mouth" :class="friend.mouth"></span>
      </article>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { ComponentPublicInstance } from 'vue'
import { onBeforeUpdate, onMounted, onUnmounted, ref } from 'vue'

const friends = [
  { name: 'purple', mouth: 'mouth-smile' },
  { name: 'orange', mouth: 'mouth-happy' },
  { name: 'black', mouth: 'mouth-none' },
  { name: 'yellow', mouth: 'mouth-flat' }
]

const eyeRefs = ref<HTMLElement[]>([])
const lastPointer = ref<{ clientX: number; clientY: number } | null>(null)
const isPrivacyMode = ref(false)

function setEyeRef(el: Element | ComponentPublicInstance | null) {
  if (el instanceof HTMLElement) {
    eyeRefs.value.push(el)
  }
}

function shouldLookAway(event: PointerEvent | MouseEvent) {
  return document
    .elementsFromPoint(event.clientX, event.clientY)
    .some((element) => element instanceof HTMLElement && Boolean(element.closest('[data-password-field]')))
}

function movePupils(event: PointerEvent | MouseEvent) {
  lastPointer.value = {
    clientX: event.clientX,
    clientY: event.clientY
  }

  if (!eyeRefs.value.length) return

  isPrivacyMode.value = shouldLookAway(event)

  eyeRefs.value.forEach((eye) => {
    const pupil = eye.querySelector<HTMLElement>('.blob-pupil')
    if (!pupil) return

    const rect = eye.getBoundingClientRect()
    const centerX = rect.left + rect.width / 2
    const centerY = rect.top + rect.height / 2
    const angle = Math.atan2(event.clientY - centerY, event.clientX - centerX)
    const distance = 5.5
    const direction = isPrivacyMode.value ? -1 : 1

    const x = Math.cos(angle) * distance * direction
    const y = Math.sin(angle) * distance * direction
    pupil.style.transform = `translate(${x}px, ${y}px)`
  })
}

function setPrivacyLook() {
  if (lastPointer.value) {
    movePupils(lastPointer.value as MouseEvent)
    return
  }

  eyeRefs.value.forEach((eye) => {
    const pupil = eye.querySelector<HTMLElement>('.blob-pupil')
    if (pupil) {
      pupil.style.transform = 'translate(-4px, 2px)'
    }
  })
}

function handleFocusIn(event: FocusEvent) {
  const target = event.target
  if (!(target instanceof HTMLElement)) return
  if (!target.closest('[data-password-field]')) return

  if (lastPointer.value) {
    movePupils(lastPointer.value as MouseEvent)
  }
}

function handleFocusOut() {
  isPrivacyMode.value = false
  if (lastPointer.value) {
    movePupils(lastPointer.value as MouseEvent)
  }
}

function resetToNormalLook() {
  isPrivacyMode.value = false
  if (lastPointer.value) {
    movePupils(lastPointer.value as MouseEvent)
    return
  }

  eyeRefs.value.forEach((eye) => {
    const pupil = eye.querySelector<HTMLElement>('.blob-pupil')
    if (pupil) {
      pupil.style.transform = 'translate(0, 0)'
    }
  })
}

function handleWindowMouseOut(event: MouseEvent) {
  if (event.relatedTarget === null) {
    resetToNormalLook()
  }
}

function handlePointerDown(event: PointerEvent) {
  movePupils(event)
}

function handleMouseDown(event: MouseEvent) {
  movePupils(event)
}

onBeforeUpdate(() => {
  eyeRefs.value = []
})

onMounted(() => {
  window.addEventListener('pointermove', movePupils)
  window.addEventListener('mousemove', movePupils)
  window.addEventListener('pointerdown', handlePointerDown)
  window.addEventListener('mousedown', handleMouseDown)
  window.addEventListener('focusin', handleFocusIn)
  window.addEventListener('focusout', handleFocusOut)
  window.addEventListener('mouseout', handleWindowMouseOut)
  window.addEventListener('blur', resetToNormalLook)
})

onUnmounted(() => {
  window.removeEventListener('pointermove', movePupils)
  window.removeEventListener('mousemove', movePupils)
  window.removeEventListener('pointerdown', handlePointerDown)
  window.removeEventListener('mousedown', handleMouseDown)
  window.removeEventListener('focusin', handleFocusIn)
  window.removeEventListener('focusout', handleFocusOut)
  window.removeEventListener('mouseout', handleWindowMouseOut)
  window.removeEventListener('blur', resetToNormalLook)
})
</script>
