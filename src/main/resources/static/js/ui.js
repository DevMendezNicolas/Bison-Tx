(() => {
    const resolverElemento = (ref) => {
        if (!ref) return null;
        return typeof ref === 'string' ? document.getElementById(ref) : ref;
    };

    const obtenerBackdropDrawer = (drawer, backdropRef) => {
        if (backdropRef) {
            return resolverElemento(backdropRef);
        }
        if (!drawer) return null;
        const explicitId = drawer.getAttribute('data-drawer-backdrop-id');
        if (explicitId) {
            return document.getElementById(explicitId);
        }
        if (drawer.id) {
            const porConvencion = document.getElementById(`${drawer.id}-backdrop`);
            if (porConvencion) return porConvencion;
        }
        return document.querySelector('[data-drawer-backdrop]');
    };

    const hayPanelBloqueandoScroll = () => {
        const drawerAbierto = document.querySelector('[data-drawer-panel][data-drawer-open="true"]');
        if (drawerAbierto) return true;

        const sidebar = document.getElementById('sidebar-principal');
        const backdropSidebar = document.getElementById('sidebar-backdrop');
        return Boolean(sidebar && backdropSidebar && !backdropSidebar.classList.contains('hidden'));
    };

    const sincronizarScrollBody = () => {
        if (hayPanelBloqueandoScroll()) {
            document.body.classList.add('overflow-hidden');
        } else {
            document.body.classList.remove('overflow-hidden');
        }
    };

    const enfocarAutofocusDrawer = (drawer) => {
        if (!drawer) return;
        requestAnimationFrame(() => {
            const campo = drawer.querySelector('[data-drawer-autofocus]');
            if (campo && typeof campo.focus === 'function') {
                campo.focus({ preventScroll: true });
            }
        });
    };

    const abrirDrawer = (drawerRef, backdropRef) => {
        const drawer = resolverElemento(drawerRef);
        if (!drawer) return;
        const backdrop = obtenerBackdropDrawer(drawer, backdropRef);

        drawer.removeAttribute('inert');
        drawer.classList.remove('translate-x-full');
        drawer.classList.add('translate-x-0');
        drawer.setAttribute('data-drawer-open', 'true');
        backdrop?.classList.remove('hidden');

        sincronizarScrollBody();
        enfocarAutofocusDrawer(drawer);
    };

    const cerrarDrawer = (drawerRef, backdropRef) => {
        const drawer = resolverElemento(drawerRef);
        if (!drawer) return;
        const backdrop = obtenerBackdropDrawer(drawer, backdropRef);

        if (document.activeElement instanceof HTMLElement && drawer.contains(document.activeElement)) {
            document.activeElement.blur();
        }
        drawer.setAttribute('inert', '');
        drawer.classList.add('translate-x-full');
        drawer.classList.remove('translate-x-0');
        drawer.setAttribute('data-drawer-open', 'false');
        backdrop?.classList.add('hidden');

        sincronizarScrollBody();
    };

    const cerrarTodosLosDrawers = () => {
        document.querySelectorAll('[data-drawer-panel][data-drawer-open="true"]').forEach((panel) => {
            cerrarDrawer(panel);
        });
    };

    window.abrirDrawer = abrirDrawer;
    window.cerrarDrawer = cerrarDrawer;
    window.abrirDrawerDeporte = () => abrirDrawer('drawer-deporte', 'drawer-deporte-backdrop');
    window.cerrarDrawerDeporte = () => cerrarDrawer('drawer-deporte', 'drawer-deporte-backdrop');
    window.abrirDrawerAlias = () => abrirDrawer('drawer-alias', 'drawer-alias-backdrop');
    window.cerrarDrawerAlias = () => cerrarDrawer('drawer-alias', 'drawer-alias-backdrop');
    window.abrirDrawerTurno = () => abrirDrawer('drawer-turno', 'drawer-turno-backdrop');
    window.cerrarDrawerTurno = () => cerrarDrawer('drawer-turno', 'drawer-turno-backdrop');

    document.addEventListener('click', (evt) => {
        const target = evt.target;
        if (!(target instanceof Element)) return;

        // 1. Confirmaciones inline unificadas
        const btnConfirmToggle = target.closest('[data-confirm-toggle]');
        if (btnConfirmToggle) {
            const panelId = btnConfirmToggle.getAttribute('data-confirm-toggle');
            const panel = panelId ? document.getElementById(panelId) : null;
            if (!panel) return;

            const estabaOculto = panel.classList.contains('hidden');
            document.querySelectorAll('[data-confirm-panel]').forEach((otroPanel) => {
                if (otroPanel !== panel) {
                    otroPanel.classList.add('hidden');
                }
            });
            document.querySelectorAll('[data-confirm-toggle]').forEach((otroBtn) => {
                if (otroBtn !== btnConfirmToggle) {
                    otroBtn.setAttribute('aria-expanded', 'false');
                }
            });

            panel.classList.toggle('hidden', !estabaOculto);
            btnConfirmToggle.setAttribute('aria-expanded', String(estabaOculto));
            return;
        }

        const btnConfirmClose = target.closest('[data-confirm-close]');
        if (btnConfirmClose) {
            const panelId = btnConfirmClose.getAttribute('data-confirm-close');
            const panel = panelId
                ? document.getElementById(panelId)
                : btnConfirmClose.closest('[data-confirm-panel]');
            if (panel) {
                panel.classList.add('hidden');
                if (panel.id) {
                    document
                        .querySelectorAll(`[data-confirm-toggle="${panel.id}"]`)
                        .forEach((btn) => btn.setAttribute('aria-expanded', 'false'));
                }
            }
            return;
        }

        // 2. Toggle genérico de contraseña
        const btnTogglePassword = target.closest('[data-toggle-password]');
        if (btnTogglePassword) {
            const inputId = btnTogglePassword.getAttribute('data-toggle-password');
            const input = inputId ? document.getElementById(inputId) : null;
            if (!input) return;

            const mostrar = input.type === 'password';
            input.type = mostrar ? 'text' : 'password';
            btnTogglePassword.setAttribute('aria-pressed', String(mostrar));

            const icono = btnTogglePassword.querySelector('[data-password-icon]');
            if (icono) {
                icono.setAttribute('data-lucide', mostrar ? 'eye-off' : 'eye');
                if (window.lucide) {
                    window.lucide.createIcons();
                }
            }
            return;
        }

        // 3. Cierre de drawer por backdrop si usa atributo data-drawer-backdrop
        const backdrop = target.closest('[data-drawer-backdrop]');
        if (backdrop) {
            const drawerId = backdrop.getAttribute('data-drawer-backdrop');
            if (drawerId) {
                cerrarDrawer(drawerId, backdrop);
            } else {
                cerrarTodosLosDrawers();
            }
        }
    });

    document.addEventListener('keydown', (evt) => {
        if (evt.key !== 'Escape') return;
        const hayAbiertos = document.querySelector('[data-drawer-panel][data-drawer-open="true"]');
        if (hayAbiertos) {
            cerrarTodosLosDrawers();
        }
    });

    document.addEventListener('DOMContentLoaded', () => {
        if (window.lucide) {
            window.lucide.createIcons();
        }
        const drawerInicial = document.querySelector('[data-drawer-panel][data-drawer-open="true"]');
        if (drawerInicial) {
            sincronizarScrollBody();
            enfocarAutofocusDrawer(drawerInicial);
        }
    });

    document.addEventListener('transitionend', (evt) => {
        const panel = evt.target;
        if (!(panel instanceof HTMLElement)) return;
        if (!panel.matches('[data-drawer-panel][data-drawer-clear-on-close="true"]')) return;
        if (panel.getAttribute('data-drawer-open') === 'false') {
            const contenido = panel.querySelector('[data-drawer-content]');
            if (contenido) {
                contenido.innerHTML = '';
            }
        }
    });

    document.addEventListener('htmx:afterSwap', (evt) => {
        if (window.lucide) {
            window.lucide.createIcons();
        }
        const swapTarget = evt.detail?.target;
        const drawerPanel = swapTarget?.closest?.('[data-drawer-panel]');
        if (drawerPanel && swapTarget?.hasAttribute?.('data-drawer-content')) {
            abrirDrawer(drawerPanel);
        }
    });

    const LIMITE_IMAGEN_BYTES = 5 * 1024 * 1024;
    const EXTENSIONES_PERMITIDAS = ['.jpg', '.jpeg', '.jfif', '.png', '.webp'];
    const TIPOS_MIME_PERMITIDOS = new Set(['image/jpeg', 'image/jpg', 'image/pjpeg', 'image/png', 'image/webp']);

    const resolverSelector = (elemento) => (elemento ? document.querySelector(elemento) : null);

    const revocarBlobAnterior = (previewEl) => {
        if (previewEl?.dataset?.blobUrl) {
            URL.revokeObjectURL(previewEl.dataset.blobUrl);
            delete previewEl.dataset.blobUrl;
        }
    };

    const mostrarEstadoImagen = (previewEl, placeholderEl, src) => {
        if (!previewEl) {
            return;
        }
        if (src) {
            previewEl.src = src;
            previewEl.classList.remove('hidden');
            placeholderEl?.classList.add('hidden');
        } else {
            previewEl.removeAttribute('src');
            previewEl.classList.add('hidden');
            placeholderEl?.classList.remove('hidden');
        }
    };

    const esArchivoImagenValido = (file) => {
        const nombre = (file.name || '').toLowerCase();
        const extValida = EXTENSIONES_PERMITIDAS.some((ext) => nombre.endsWith(ext));
        const mimeValido = !file.type || TIPOS_MIME_PERMITIDOS.has(file.type.toLowerCase());
        return extValida && mimeValido;
    };

    document.addEventListener('change', (evt) => {
        const fileInput = evt.target?.closest?.('[data-image-upload]');
        if (fileInput) {
            const previewEl = resolverSelector(fileInput.dataset.imagePreview);
            const errorEl = resolverSelector(fileInput.dataset.imageError);
            const removeEl = resolverSelector(fileInput.dataset.imageRemoveTarget);
            const placeholderEl = resolverSelector(fileInput.dataset.imagePlaceholder);
            const defaultSrc = fileInput.dataset.imageDefault || '';
            const initialSrc = previewEl?.dataset?.initialSrc || '';

            const file = fileInput.files?.[0];
            if (!file) {
                return;
            }

            if (!esArchivoImagenValido(file)) {
                if (errorEl) {
                    errorEl.textContent = 'Formato no válido. Solo se permiten imágenes JPG, JPEG, PNG o WEBP.';
                    errorEl.classList.remove('hidden');
                }
                fileInput.value = '';
                revocarBlobAnterior(previewEl);
                mostrarEstadoImagen(previewEl, placeholderEl, initialSrc || defaultSrc);
                return;
            }

            if (file.size > LIMITE_IMAGEN_BYTES) {
                if (errorEl) {
                    errorEl.textContent = 'La imagen supera el tamaño máximo permitido de 5 MB.';
                    errorEl.classList.remove('hidden');
                }
                fileInput.value = '';
                revocarBlobAnterior(previewEl);
                mostrarEstadoImagen(previewEl, placeholderEl, initialSrc || defaultSrc);
                return;
            }

            if (errorEl) {
                errorEl.textContent = '';
                errorEl.classList.add('hidden');
            }
            if (removeEl) {
                removeEl.checked = false;
            }
            revocarBlobAnterior(previewEl);
            const blobUrl = URL.createObjectURL(file);
            if (previewEl) {
                previewEl.dataset.blobUrl = blobUrl;
            }
            mostrarEstadoImagen(previewEl, placeholderEl, blobUrl);
            return;
        }

        const removeCheckbox = evt.target?.closest?.('[data-image-remove]');
        if (removeCheckbox) {
            const fileInputTarget = resolverSelector(removeCheckbox.dataset.imageInput);
            const previewEl = resolverSelector(removeCheckbox.dataset.imagePreview);
            const errorEl = resolverSelector(removeCheckbox.dataset.imageError);
            const placeholderEl = resolverSelector(removeCheckbox.dataset.imagePlaceholder);
            const defaultSrc = removeCheckbox.dataset.imageDefault || '';
            const initialSrc = previewEl?.dataset?.initialSrc || '';

            if (errorEl) {
                errorEl.textContent = '';
                errorEl.classList.add('hidden');
            }

            if (removeCheckbox.checked) {
                if (fileInputTarget) {
                    fileInputTarget.value = '';
                }
                revocarBlobAnterior(previewEl);
                mostrarEstadoImagen(previewEl, placeholderEl, defaultSrc);
            } else if (!fileInputTarget?.files?.length) {
                mostrarEstadoImagen(previewEl, placeholderEl, initialSrc || defaultSrc);
            }
        }
    });
})();
