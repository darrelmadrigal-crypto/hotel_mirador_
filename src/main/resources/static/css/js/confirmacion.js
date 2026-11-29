document.addEventListener("DOMContentLoaded", function () {
    // 1. Estilos del cuadro de diálogo con la paleta de Hotel Mirador
    const style = document.createElement("style");
    style.textContent = `
        .hm-overlay {
            position: fixed; inset: 0; background: rgba(11, 25, 44, 0.65);
            backdrop-filter: blur(3px); display: none; align-items: center;
            justify-content: center; z-index: 9999; animation: hmFade 0.2s ease;
        }
        .hm-modal {
            background: #ffffff; border-radius: 14px; padding: 28px; width: 90%;
            max-width: 400px; box-shadow: 0 20px 35px rgba(0, 0, 0, 0.25);
            border-top: 5px solid #c69c53; text-align: center; font-family: inherit;
        }
        .hm-icon {
            width: 52px; height: 52px; margin: 0 auto 14px; border-radius: 50%;
            background: #fee2e2; color: #991b1b; display: flex; align-items: center;
            justify-content: center; font-size: 24px; font-weight: bold;
        }
        .hm-title { color: #0b192c; font-size: 19px; font-weight: 700; margin: 0 0 8px; }
        .hm-msg { color: #64748b; font-size: 14px; margin: 0 0 22px; line-height: 1.5; }
        .hm-actions { display: flex; gap: 10px; justify-content: center; }
        .hm-btn-cancel {
            background: #e2e8f0; color: #0b192c; border: none; padding: 10px 18px;
            border-radius: 8px; font-weight: 600; cursor: pointer; font-size: 14px;
        }
        .hm-btn-cancel:hover { background: #cbd5e1; }
        .hm-btn-confirm {
            background: #991b1b; color: #ffffff; border: none; padding: 10px 18px;
            border-radius: 8px; font-weight: 600; cursor: pointer; font-size: 14px;
        }
        .hm-btn-confirm:hover { background: #7f1d1d; }
        @keyframes hmFade { from { opacity: 0; } to { opacity: 1; } }
    `;
    document.head.appendChild(style);

    // 2. Estructura HTML del modal
    const overlay = document.createElement("div");
    overlay.className = "hm-overlay";
    overlay.innerHTML = `
        <div class="hm-modal">
            <div class="hm-icon">!</div>
            <h3 class="hm-title">Confirmar eliminación</h3>
            <p class="hm-msg" id="hmModalText">¿Está seguro de que desea eliminar este registro?</p>
            <div class="hm-actions">
                <button type="button" class="hm-btn-cancel" id="hmBtnCancel">Cancelar</button>
                <button type="button" class="hm-btn-confirm" id="hmBtnConfirm">Sí, eliminar</button>
            </div>
        </div>
    `;
    document.body.appendChild(overlay);

    let urlDestino = null;

    // 3. Reemplazar automáticamente la alerta fea en todos los botones .btn-del
    document.querySelectorAll("a.btn-del").forEach(boton => {
        const onclickAttr = boton.getAttribute("onclick") || "";
        const match = onclickAttr.match(/confirm\(['"](.+?)['"]\)/);
        const mensaje = match ? match[1] : "¿Está seguro de que desea eliminar este registro? Esta acción no se puede deshacer.";

        boton.removeAttribute("onclick");

        boton.addEventListener("click", function (e) {
            e.preventDefault();
            urlDestino = this.getAttribute("href");
            document.getElementById("hmModalText").textContent = mensaje;
            overlay.style.display = "flex";
        });
    });

    document.getElementById("hmBtnCancel").addEventListener("click", () => {
        overlay.style.display = "none";
        urlDestino = null;
    });

    document.getElementById("hmBtnConfirm").addEventListener("click", () => {
        if (urlDestino) window.location.href = urlDestino;
    });

    overlay.addEventListener("click", (e) => {
        if (e.target === overlay) {
            overlay.style.display = "none";
            urlDestino = null;
        }
    });
});