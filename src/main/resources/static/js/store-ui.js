// DEVHOBBY GUNDAM STORE - Full JSON-Backed Interactive UI (Cart Drawer, DB AI Chatbox, Wishlist, Live Validation, News/Contact)
(function () {
    'use strict';

    const WISHLIST_KEY = 'devhobby_wishlist_v1';
    const FREE_SHIP_THRESHOLD = 1000000;
    const VN_PHONE_REGEX = /^(0|\+84)(3|5|7|8|9)[0-9]{8}$/;
    const EMAIL_REGEX = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

    const NEWS_ARTICLES = [
        {
            id: 'pg-unleashed-restock',
            category: 'Hàng mới về',
            date: '15/04/2026',
            title: 'PG Unleashed 1/60 RX-78-2 Gundam đợt Restock 2026',
            excerpt: 'Phiên bản Perfect Grade Unleashed huyền thoại đã cập bến kho DEVHOBBY với số lượng giới hạn.',
            image: '/images/hero-gundam-hangar.jpg',
            content: 'Phiên bản Perfect Grade Unleashed 1/60 RX-78-2 Gundam tiếp tục là đỉnh cao kỹ thuật Gunpla của Bandai Spirits với khung xương đa tầng kim loại, hệ thống LED tích hợp ở đầu và lò phản ứng ngực, cùng hơn 90 điểm khớp linh hoạt.'
        },
        {
            id: 'mgex-strike-freedom',
            category: 'Hàng mới về',
            date: '12/04/2026',
            title: 'Về hàng MGEX 1/100 Strike Freedom & Combo Decal Nước',
            excerpt: 'Bộ kit mạ vàng 3 sắc độ đẹp nhất phân khúc 1/100 đã sẵn hàng kèm ưu đãi decal.',
            image: '/images/product-mgex-strike.jpg',
            content: 'MGEX 1/100 Strike Freedom Gundam nổi bật với kết cấu khung Extreme Metallic Combination gồm 3 tông vàng mạ tĩnh điện, chi tiết khắc chìm sắc nét và bộ cánh Super Dragoon hoành tráng.'
        },
        {
            id: 'mg-gundam-vidar',
            category: 'Sắp mở bán',
            date: '20/04/2026',
            title: 'MG 1/100 Gundam Vidar (Iron-Blooded Orphans) bản cập nhật khung Gundam Frame',
            excerpt: 'Mẫu Master Grade được chờ đón nhất từ IBO với khung xương mới và bộ súng đôi Burst Saber.',
            image: '/images/product-pg-unleashed.jpg',
            content: 'Sau thành công của MG Barbatos, Bandai tiếp tục tung ra MG 1/100 Gundam Vidar với bộ khung Gundam Frame nâng cấp xi-lanh thủy lực kim loại cực kỳ chắc chắn.'
        },
        {
            id: 'tamiya-gaia-tools',
            category: 'Hàng mới về',
            date: '10/04/2026',
            title: 'Combo Kìm cắt 1 lưỡi Tamiya 74035 & Sơn Lacquer Gaia Notes',
            excerpt: 'Bộ dụng cụ thiết yếu giúp xử lý vết cắt mượt, không trắng nhựa và lên màu metallic chuẩn xác.',
            image: '/images/product-hobby-tools.jpg',
            content: 'DEVHOBBY hiện có sẵn đầy đủ kìm cắt 1 lưỡi Tamiya 74035, dao trổ, nhíp dán decal và dòng sơn Gaia Ex-Silver, Star Bright Gold.'
        },
        {
            id: 'tokusatsu-csm-preorder',
            category: 'Pre Order',
            date: '25/04/2026',
            title: 'Mở đặt trước Complete Selection Modification (CSM) & DX Sentai Robo',
            excerpt: 'Nhận cọc các dòng Belt Kamen Rider CSM bản 2026 và Super Sentai Mecha chính hãng Bandai.',
            image: '/images/product-tokusatsu.jpg',
            content: 'DEVHOBBY mở cổng Pre-order các dòng Tokusatsu cao cấp: DX Boonboomger Robo, CSM Faiz Gear Ver.2 và các mẫu Figure-rise Standard Kamen Rider.'
        },
        {
            id: 'third-party-motor-nuclear',
            category: 'Pre Order',
            date: '18/04/2026',
            title: 'Motor Nuclear MNP-XH05W & MNP-XH15 Lu Bu khung hợp kim Diecast',
            excerpt: 'Dòng Mecha Trung Quốc khung kim loại nguyên khối cực nặng tay với giáp hiệu ứng sắc sảo.',
            image: '/images/MNP-XH15-lubu.jpg',
            content: 'Các mẫu Third-Party từ Motor Nuclear luôn cháy hàng nhờ khung xương hợp kim diecast lắp sẵn siêu bền và hiệu ứng part trong suốt.'
        }
    ];

    function formatVnd(amount) {
        const n = Math.round(Number(amount) || 0);
        return n.toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.') + 'đ';
    }

    function escapeHtml(str) {
        return String(str || '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    // ==========================================
    // 1. LIVE PHONE & EMAIL VALIDATION
    // ==========================================
    window.validatePhoneField = function (inputEl, badgeId) {
        if (!inputEl) return true;
        const val = inputEl.value.trim();
        const badge = badgeId ? document.getElementById(badgeId) : null;
        if (!val) {
            if (badge) badge.classList.add('hidden');
            inputEl.classList.remove('border-emerald-500', 'border-red-500');
            return false;
        }
        const ok = VN_PHONE_REGEX.test(val);
        inputEl.classList.toggle('border-emerald-500', ok);
        inputEl.classList.toggle('border-red-500', !ok);
        if (badge) {
            badge.classList.remove('hidden');
            badge.textContent = ok ? 'SĐT hợp lệ' : 'SĐT VN không hợp lệ';
            badge.className = ok
                ? 'text-[10px] font-bold px-2 py-0.5 rounded bg-emerald-100 text-emerald-700'
                : 'text-[10px] font-bold px-2 py-0.5 rounded bg-red-100 text-red-700';
        }
        return ok;
    };

    window.validateEmailField = function (inputEl, badgeId) {
        if (!inputEl) return true;
        const val = inputEl.value.trim();
        const badge = badgeId ? document.getElementById(badgeId) : null;
        if (!val) {
            if (badge) badge.classList.add('hidden');
            inputEl.classList.remove('border-emerald-500', 'border-red-500');
            return false;
        }
        const ok = EMAIL_REGEX.test(val);
        inputEl.classList.toggle('border-emerald-500', ok);
        inputEl.classList.toggle('border-red-500', !ok);
        if (badge) {
            badge.classList.remove('hidden');
            badge.textContent = ok ? 'Email hợp lệ' : 'Email sai định dạng';
            badge.className = ok
                ? 'text-[10px] font-bold px-2 py-0.5 rounded bg-emerald-100 text-emerald-700'
                : 'text-[10px] font-bold px-2 py-0.5 rounded bg-red-100 text-red-700';
        }
        return ok;
    };

    // ==========================================
    // 2. WISHLIST (localStorage)
    // ==========================================
    function getWishlist() {
        try {
            const raw = localStorage.getItem(WISHLIST_KEY);
            return raw ? JSON.parse(raw) : [];
        } catch (e) {
            return [];
        }
    }

    function saveWishlist(list) {
        try {
            localStorage.setItem(WISHLIST_KEY, JSON.stringify(list));
        } catch (e) {}
        syncWishlistUI();
    }

    function syncWishlistUI() {
        const list = getWishlist();
        const badge = document.getElementById('wishlistCount');
        if (badge) {
            badge.textContent = list.length;
            badge.classList.toggle('hidden', list.length === 0);
        }

        document.querySelectorAll('[data-wishlist-btn]').forEach(btn => {
            const id = btn.getAttribute('data-product-id');
            const active = list.some(item => String(item.id) === String(id));
            const svg = btn.querySelector('svg');
            if (active) {
                btn.classList.add('bg-rose-500', 'text-white', 'border-rose-500');
                btn.classList.remove('bg-white/90', 'text-slate-600', 'border-slate-200');
                if (svg) svg.setAttribute('fill', 'currentColor');
            } else {
                btn.classList.remove('bg-rose-500', 'text-white', 'border-rose-500');
                btn.classList.add('bg-white/90', 'text-slate-600', 'border-slate-200');
                if (svg) svg.setAttribute('fill', 'none');
            }
        });

        renderWishlistDrawer();
    }

    window.toggleWishlist = function (btn) {
        const id = btn.getAttribute('data-product-id');
        const name = btn.getAttribute('data-product-name') || 'Mô hình Gundam';
        const price = btn.getAttribute('data-product-price') || '0';
        const image = btn.getAttribute('data-product-image') || '/images/hero-gundam-hangar.jpg';

        let list = getWishlist();
        const idx = list.findIndex(item => String(item.id) === String(id));
        if (idx >= 0) {
            list.splice(idx, 1);
            showToast('Đã xóa khỏi danh sách yêu thích');
        } else {
            list.unshift({ id, name, price, image });
            showToast('Đã lưu vào danh sách yêu thích ♥');
        }
        saveWishlist(list);
    };

    window.removeWishlistItem = function (id) {
        saveWishlist(getWishlist().filter(item => String(item.id) !== String(id)));
    };

    window.clearWishlist = function () {
        saveWishlist([]);
    };

    window.openWishlistDrawer = function () {
        const drawer = document.getElementById('wishlistDrawer');
        if (drawer) {
            drawer.classList.remove('hidden');
            renderWishlistDrawer();
        }
    };

    window.closeWishlistDrawer = function () {
        const drawer = document.getElementById('wishlistDrawer');
        if (drawer) drawer.classList.add('hidden');
    };

    function renderWishlistDrawer() {
        const container = document.getElementById('wishlistItemsContainer');
        if (!container) return;
        const list = getWishlist();
        if (list.length === 0) {
            container.innerHTML = `
                <div class="text-center py-12 px-4">
                    <p class="text-sm font-bold text-slate-700">Chưa có mô hình yêu thích</p>
                    <p class="text-xs text-slate-500 mt-1">Nhấn biểu tượng ♥ trên thẻ sản phẩm để lưu lại.</p>
                </div>`;
            return;
        }
        container.innerHTML = list.map(item => `
            <div class="flex items-center gap-3 p-3 rounded-xl border border-slate-200 bg-white">
                <a href="/product/${escapeHtml(item.id)}" class="w-16 h-16 rounded-lg overflow-hidden bg-slate-100 shrink-0 border border-slate-100">
                    <img src="${escapeHtml(item.image)}" alt="${escapeHtml(item.name)}" class="w-full h-full object-cover">
                </a>
                <div class="flex-1 min-w-0">
                    <a href="/product/${escapeHtml(item.id)}" class="text-xs font-bold text-slate-900 hover:text-blue-600 line-clamp-2">${escapeHtml(item.name)}</a>
                    <div class="font-mono-num text-xs font-extrabold text-red-600 mt-1">${formatVnd(item.price)}</div>
                    <button type="button" onclick="addToCartJson(${escapeHtml(item.id)}, 1)" class="mt-1.5 text-[11px] font-bold text-blue-600 hover:underline">+ Thêm vào giỏ</button>
                </div>
                <button type="button" onclick="removeWishlistItem('${escapeHtml(item.id)}')" class="p-1.5 text-slate-400 hover:text-red-600 rounded-lg" title="Xóa">&times;</button>
            </div>
        `).join('');
    }

    // ==========================================
    // 3. JSON-BACKED GIỎ HÀNG SESSION DRAWER
    // ==========================================
    window.addToCartJson = async function (productId, qty) {
        try {
            const res = await fetch('/api/cart/add', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                credentials: 'same-origin',
                body: JSON.stringify({ productId: productId, quantity: qty || 1 })
            });
            const data = await res.json();
            renderCartFromJson(data);
            window.openCartDrawer(true);
            showToast('Đã thêm sản phẩm vào Giỏ hàng Session!');
        } catch (err) {
            showToast('Không thể thêm sản phẩm vào giỏ hàng.');
        }
    };

    window.openCartDrawer = function (skipFetch) {
        const drawer = document.getElementById('cartDrawer');
        if (!drawer) {
            window.location.href = '/cart';
            return;
        }
        drawer.classList.remove('hidden');
        if (!skipFetch) refreshCartDrawer();
    };

    window.closeCartDrawer = function () {
        const drawer = document.getElementById('cartDrawer');
        if (drawer) drawer.classList.add('hidden');
    };

    window.applyCartVoucher = async function (codeOverride) {
        const input = document.getElementById('cartVoucherInput');
        const code = (codeOverride !== undefined ? codeOverride : (input ? input.value : '')).trim().toUpperCase();
        if (input) input.value = code;
        try {
            const res = await fetch('/api/voucher/validate', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                credentials: 'same-origin',
                body: JSON.stringify({ code: code })
            });
            const data = await res.json();
            showToast(data.message || 'Đã kiểm tra mã');
            if (data.valid) refreshCartDrawer();
        } catch (err) {
            showToast('Lỗi kiểm tra mã ưu đãi');
        }
    };

    async function refreshCartDrawer() {
        const body = document.getElementById('cartDrawerItems');
        if (!body) return;
        body.innerHTML = `<div class="py-10 text-center text-xs text-slate-400 font-semibold">Đang tải JSON Giỏ hàng Session...</div>`;
        try {
            const res = await fetch('/api/cart', { credentials: 'same-origin' });
            const data = await res.json();
            renderCartFromJson(data);
        } catch (err) {
            body.innerHTML = `<div class="p-6 text-center text-xs text-red-500">Không thể tải giỏ hàng. <a href="/cart" class="underline font-bold">Mở trang Giỏ hàng</a></div>`;
        }
    }

    function renderCartFromJson(data) {
        const body = document.getElementById('cartDrawerItems');
        const footer = document.getElementById('cartDrawerFooter');
        const badge = document.getElementById('headerCartCount');
        if (badge) badge.textContent = data.count || 0;
        if (!body) return;

        const items = data.items || [];
        if (items.length === 0) {
            body.innerHTML = `
                <div class="text-center py-12 px-4">
                    <p class="text-sm font-bold text-slate-700">Giỏ hàng Session đang trống</p>
                    <p class="text-xs text-slate-500 mt-1">Thêm mô hình từ Danh mục để bắt đầu đặt hàng.</p>
                    <a href="/catalog" class="inline-block mt-4 px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-bold hover:bg-blue-700">Khám phá kho Kit</a>
                </div>`;
            if (footer) footer.classList.add('hidden');
            return;
        }

        body.innerHTML = items.map(item => {
            const origPrice = Math.round((item.price || 0) * 1.08);
            const img = item.image || '/images/hero-gundam-hangar.jpg';
            return `
                <div class="flex items-start gap-3 pb-4 border-b border-slate-100">
                    <a href="/product/${escapeHtml(item.productId)}" class="w-16 h-16 rounded-xl overflow-hidden bg-slate-100 border border-slate-200 shrink-0">
                        <img src="${escapeHtml(img)}" alt="${escapeHtml(item.productName)}" class="w-full h-full object-cover">
                    </a>
                    <div class="flex-1 min-w-0">
                        <div class="flex items-start justify-between gap-2">
                            <a href="/product/${escapeHtml(item.productId)}" class="text-xs font-bold text-slate-900 hover:text-blue-600 line-clamp-2">${escapeHtml(item.productName)}</a>
                            <span class="shrink-0 inline-flex items-center px-1.5 py-0.5 rounded bg-amber-100 text-amber-800 text-[10px] font-extrabold">⚡ SALE</span>
                        </div>
                        <div class="mt-1 flex items-baseline gap-2">
                            <span class="font-mono-num text-xs font-extrabold text-red-600">${formatVnd(item.price)}</span>
                            <span class="font-mono-num text-[11px] text-slate-400 line-through">${formatVnd(origPrice)}</span>
                        </div>
                        <div class="mt-2.5 flex items-center justify-between">
                            <div class="inline-flex items-center border border-slate-200 rounded-lg bg-white">
                                <button type="button" onclick="updateDrawerCartQty(${item.productId}, ${item.quantity - 1})" class="w-7 h-7 flex items-center justify-center text-slate-600 hover:bg-slate-100 font-bold text-xs">−</button>
                                <span class="w-7 text-center font-mono-num text-xs font-bold text-slate-900">${item.quantity}</span>
                                <button type="button" onclick="updateDrawerCartQty(${item.productId}, ${item.quantity + 1})" class="w-7 h-7 flex items-center justify-center text-slate-600 hover:bg-slate-100 font-bold text-xs">+</button>
                            </div>
                            <button type="button" onclick="removeDrawerCartItem(${item.productId})" class="p-1.5 text-slate-400 hover:text-red-600 rounded-lg hover:bg-red-50 transition-colors" title="Xóa khỏi giỏ">
                                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/></svg>
                            </button>
                        </div>
                    </div>
                </div>`;
        }).join('');

        if (footer) {
            footer.classList.remove('hidden');
            const voucherInput = document.getElementById('cartVoucherInput');
            if (voucherInput && data.voucherCode) voucherInput.value = data.voucherCode;

            const subtotal = data.subtotal || 0;
            const discount = data.discount || 0;
            const finalTotal = data.finalTotal || subtotal;

            const shipText = document.getElementById('cartShipText');
            const shipBar = document.getElementById('cartShipBar');
            if (shipText && shipBar) {
                const pct = Math.min(100, Math.round((subtotal / FREE_SHIP_THRESHOLD) * 100));
                shipBar.style.width = pct + '%';
                shipText.textContent = subtotal >= FREE_SHIP_THRESHOLD
                    ? 'Đơn hàng đủ điều kiện miễn phí vận chuyển toàn quốc.'
                    : 'Mua thêm ' + formatVnd(FREE_SHIP_THRESHOLD - subtotal) + ' để được miễn phí vận chuyển.';
            }

            const discountRow = document.getElementById('cartDiscountRow');
            const discountAmt = document.getElementById('cartDiscountAmount');
            if (discountRow && discountAmt) {
                if (discount > 0) {
                    discountRow.classList.remove('hidden');
                    discountAmt.textContent = '-' + formatVnd(discount);
                } else {
                    discountRow.classList.add('hidden');
                }
            }

            const subtotalEl = document.getElementById('cartDrawerSubtotal');
            if (subtotalEl) subtotalEl.textContent = formatVnd(finalTotal);
        }
    }

    window.updateDrawerCartQty = async function (productId, newQty) {
        const res = await fetch('/api/cart/update', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'same-origin',
            body: JSON.stringify({ productId: productId, quantity: newQty })
        });
        renderCartFromJson(await res.json());
    };

    window.removeDrawerCartItem = async function (productId) {
        const res = await fetch('/api/cart/remove/' + encodeURIComponent(productId), {
            method: 'POST',
            credentials: 'same-origin'
        });
        renderCartFromJson(await res.json());
    };

    // ==========================================
    // 4. TIN TỨC HOT & LIÊN HỆ OVERLAYS
    // ==========================================
    let activeNewsFilter = 'Tất cả';

    window.openNewsOverlay = function (articleId) {
        const modal = document.getElementById('newsOverlay');
        if (!modal) return;
        modal.classList.remove('hidden');
        renderNewsGrid();
        if (articleId) window.openNewsArticle(articleId);
        else window.closeNewsArticle();
    };

    window.closeNewsOverlay = function () {
        const modal = document.getElementById('newsOverlay');
        if (modal) modal.classList.add('hidden');
    };

    window.filterNews = function (cat) {
        activeNewsFilter = cat;
        renderNewsGrid();
    };

    window.openNewsArticle = function (id) {
        const article = NEWS_ARTICLES.find(a => a.id === id);
        if (!article) return;
        const gridWrap = document.getElementById('newsGridWrap');
        const detailWrap = document.getElementById('newsDetailWrap');
        if (!gridWrap || !detailWrap) return;

        gridWrap.classList.add('hidden');
        detailWrap.classList.remove('hidden');
        detailWrap.innerHTML = `
            <button type="button" onclick="closeNewsArticle()" class="inline-flex items-center gap-1.5 text-xs font-bold text-blue-600 hover:text-blue-700 mb-4">
                ← Quay lại danh sách Tin tức Hot
            </button>
            <div class="rounded-2xl overflow-hidden border border-slate-200 bg-white shadow-sm">
                <img src="${escapeHtml(article.image)}" alt="${escapeHtml(article.title)}" class="w-full h-64 sm:h-80 object-cover">
                <div class="p-6 sm:p-8 space-y-4">
                    <div class="flex items-center gap-2 text-xs font-bold">
                        <span class="text-blue-600">${escapeHtml(article.category)}</span>
                        <span class="text-slate-300">·</span>
                        <span class="text-slate-500">${escapeHtml(article.date)}</span>
                    </div>
                    <h2 class="font-display text-2xl font-extrabold text-slate-900">${escapeHtml(article.title)}</h2>
                    <p class="text-sm text-slate-700 leading-relaxed">${escapeHtml(article.content)}</p>
                    <div class="pt-4 border-t border-slate-100 flex items-center gap-3">
                        <a href="/catalog" class="px-5 py-2.5 rounded-xl bg-blue-600 hover:bg-blue-700 text-white text-xs font-bold">Xem sản phẩm liên quan</a>
                        <button type="button" onclick="closeNewsArticle()" class="px-4 py-2.5 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-bold">Đóng bài viết</button>
                    </div>
                </div>
            </div>`;
    };

    window.closeNewsArticle = function () {
        const gridWrap = document.getElementById('newsGridWrap');
        const detailWrap = document.getElementById('newsDetailWrap');
        if (gridWrap) gridWrap.classList.remove('hidden');
        if (detailWrap) detailWrap.classList.add('hidden');
    };

    function renderNewsGrid() {
        const pillsEl = document.getElementById('newsFilterPills');
        const gridEl = document.getElementById('newsArticlesGrid');
        if (!pillsEl || !gridEl) return;

        const cats = ['Tất cả', 'Hàng mới về', 'Sắp mở bán', 'Pre Order'];
        pillsEl.innerHTML = cats.map(c => {
            const active = c === activeNewsFilter;
            return `<button type="button" onclick="filterNews('${c}')" class="px-4 py-2 rounded-xl text-xs font-bold transition-colors ${active ? 'bg-blue-600 text-white shadow-sm' : 'bg-white text-slate-700 border border-slate-200 hover:border-blue-400'}">${c}</button>`;
        }).join('');

        const items = activeNewsFilter === 'Tất cả' ? NEWS_ARTICLES : NEWS_ARTICLES.filter(a => a.category === activeNewsFilter);
        gridEl.innerHTML = items.map(a => `
            <article onclick="openNewsArticle('${a.id}')" class="cursor-pointer group bg-white rounded-2xl border border-slate-200 overflow-hidden hover:shadow-lg hover:-translate-y-0.5 transition-all flex flex-col">
                <div class="aspect-[16/10] bg-slate-100 overflow-hidden">
                    <img src="${escapeHtml(a.image)}" alt="${escapeHtml(a.title)}" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300">
                </div>
                <div class="p-5 flex-1 flex flex-col">
                    <div class="text-xs font-bold mb-1.5">
                        <span class="text-blue-600">${escapeHtml(a.category)}</span>
                        <span class="text-slate-300 mx-1">·</span>
                        <span class="text-slate-400">${escapeHtml(a.date)}</span>
                    </div>
                    <h3 class="font-display text-base font-extrabold text-slate-900 group-hover:text-blue-600 transition-colors line-clamp-2">${escapeHtml(a.title)}</h3>
                    <p class="text-xs text-slate-600 mt-2 line-clamp-2 leading-relaxed">${escapeHtml(a.excerpt)}</p>
                </div>
            </article>
        `).join('');
    }

    window.openContactOverlay = function () {
        const modal = document.getElementById('contactOverlay');
        if (modal) modal.classList.remove('hidden');
    };

    window.closeContactOverlay = function () {
        const modal = document.getElementById('contactOverlay');
        if (modal) modal.classList.add('hidden');
    };

    window.submitContactQuickForm = function (e) {
        e.preventDefault();
        const phoneInput = document.getElementById('contactPhoneInput');
        const emailInput = document.getElementById('contactEmailInput');
        if (phoneInput && !VN_PHONE_REGEX.test(phoneInput.value.trim())) {
            showToast('Vui lòng nhập số điện thoại Việt Nam hợp lệ (VD: 0912345678)');
            phoneInput.focus();
            return;
        }
        if (emailInput && emailInput.value.trim() && !EMAIL_REGEX.test(emailInput.value.trim())) {
            showToast('Email không đúng định dạng (VD: name@gmail.com)');
            emailInput.focus();
            return;
        }
        showToast('Đã gửi yêu cầu tư vấn! DEVHOBBY sẽ phản hồi qua Zalo/Email sớm nhất.');
        e.target.reset();
        window.closeContactOverlay();
    };

    // ==========================================
    // 5. DB-BACKED AUTOMATIC AI CHATBOX
    // ==========================================
    window.toggleAiChat = function () {
        const box = document.getElementById('aiChatPanel');
        if (!box) return;
        box.classList.toggle('hidden');
        const input = document.getElementById('aiChatInput');
        if (!box.classList.contains('hidden') && input) setTimeout(() => input.focus(), 100);
    };

    window.resetAiChat = function () {
        const log = document.getElementById('aiChatMessages');
        if (!log) return;
        log.innerHTML = `
            <div class="flex items-start gap-2.5">
                <div class="w-7 h-7 rounded-lg bg-[#0B1120] text-blue-400 flex items-center justify-center shrink-0">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"/></svg>
                </div>
                <div class="bg-white border border-slate-200 rounded-2xl rounded-tl-sm px-3.5 py-2.5 text-xs text-slate-700 leading-relaxed shadow-2xs">
                    Xin chào! Mình là <strong>DEVHOBBY AI</strong> kết nối trực tiếp dữ liệu kho SQL Server. Hãy hỏi mình gợi ý kit theo giá, cấp độ (PG/MGEX/RG/HG), tồn kho hoặc mã Flash Sale!
                </div>
            </div>`;
    };

    window.sendAiMessage = async function (presetText) {
        const input = document.getElementById('aiChatInput');
        const log = document.getElementById('aiChatMessages');
        if (!log) return;
        const msg = (presetText || (input ? input.value : '')).trim();
        if (!msg) return;
        if (input && !presetText) input.value = '';

        const userBubble = document.createElement('div');
        userBubble.className = 'flex justify-end';
        userBubble.innerHTML = `<div class="bg-blue-600 text-white rounded-2xl rounded-tr-sm px-3.5 py-2.5 text-xs max-w-[82%] leading-relaxed shadow-xs">${escapeHtml(msg)}</div>`;
        log.appendChild(userBubble);
        log.scrollTop = log.scrollHeight;

        const typing = document.createElement('div');
        typing.className = 'text-[11px] text-slate-400 italic pl-9';
        typing.textContent = 'DEVHOBBY AI đang tra cứu kho SQL Server...';
        log.appendChild(typing);
        log.scrollTop = log.scrollHeight;

        try {
            const res = await fetch('/api/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                credentials: 'same-origin',
                body: JSON.stringify({ message: msg })
            });
            const data = await res.json();
            typing.remove();

            const cardsHtml = (data.products && data.products.length > 0)
                ? `<div class="mt-2 space-y-1.5">` + data.products.map(p => `
                    <a href="/product/${escapeHtml(p.id)}" class="flex items-center gap-2 p-2 rounded-xl bg-slate-50 hover:bg-blue-50 border border-slate-200 transition-colors">
                        <img src="${escapeHtml(p.image)}" class="w-10 h-10 rounded-lg object-cover shrink-0">
                        <div class="min-w-0 flex-1">
                            <div class="text-[11px] font-bold text-slate-900 truncate">${escapeHtml(p.name)}</div>
                            <div class="flex items-center justify-between text-[10px] mt-0.5">
                                <span class="font-mono-num font-extrabold text-red-600">${formatVnd(p.price)}</span>
                                <span class="text-slate-500">Kho: ${p.stockQuantity}</span>
                            </div>
                        </div>
                    </a>`).join('') + `</div>`
                : '';

            const botBubble = document.createElement('div');
            botBubble.className = 'flex items-start gap-2.5';
            botBubble.innerHTML = `
                <div class="w-7 h-7 rounded-lg bg-[#0B1120] text-blue-400 flex items-center justify-center shrink-0">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"/></svg>
                </div>
                <div class="bg-white border border-slate-200 rounded-2xl rounded-tl-sm px-3.5 py-2.5 text-xs text-slate-700 leading-relaxed shadow-2xs max-w-[88%]">
                    <div>${escapeHtml(data.reply)}</div>
                    ${cardsHtml}
                </div>`;
            log.appendChild(botBubble);
            log.scrollTop = log.scrollHeight;
        } catch (err) {
            typing.remove();
            showToast('Không thể kết nối AI Chatbox');
        }
    };

    // ==========================================
    // 6. FLASH SALE COUNTDOWN & TOAST
    // ==========================================
    function initFlashCountdown() {
        const hEls = document.querySelectorAll('[data-cd-h]');
        const mEls = document.querySelectorAll('[data-cd-m]');
        const sEls = document.querySelectorAll('[data-cd-s]');
        if (hEls.length === 0) return;

        let remaining = 4 * 3600 + 28 * 60 + 41;
        setInterval(() => {
            remaining = remaining > 0 ? remaining - 1 : 4 * 3600 + 28 * 60 + 41;
            const h = String(Math.floor(remaining / 3600)).padStart(2, '0');
            const m = String(Math.floor((remaining % 3600) / 60)).padStart(2, '0');
            const s = String(remaining % 60).padStart(2, '0');
            hEls.forEach(el => el.textContent = h + 'h');
            mEls.forEach(el => el.textContent = m + 'm');
            sEls.forEach(el => el.textContent = s + 's');
            document.querySelectorAll('[data-cd-inline]').forEach(el => {
                el.textContent = `${h}:${m}:${s}`;
            });
        }, 1000);
    }

    window.showToast = function (text) {
        let toast = document.getElementById('devhobbyToast');
        if (!toast) {
            toast = document.createElement('div');
            toast.id = 'devhobbyToast';
            toast.className = 'fixed bottom-20 left-1/2 -translate-x-1/2 z-[70] bg-slate-900 text-white text-xs font-bold px-4 py-2.5 rounded-xl shadow-lg border border-slate-700 transition-opacity duration-200';
            document.body.appendChild(toast);
        }
        toast.textContent = text;
        toast.style.opacity = '1';
        clearTimeout(toast._timer);
        toast._timer = setTimeout(() => { toast.style.opacity = '0'; }, 2600);
    };

    document.addEventListener('DOMContentLoaded', function () {
        syncWishlistUI();
        initFlashCountdown();
        const pathEl = document.getElementById('currentPathLabel');
        if (pathEl) pathEl.textContent = window.location.pathname || '/';
    });
})();