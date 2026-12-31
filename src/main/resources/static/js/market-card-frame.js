(function (global) {
    function documentHtml(html) {
        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><style>"
            + "html { margin: 0; padding: 0; overflow: hidden; }\n"
            + "body { margin: 0; padding: 0; overflow: hidden; font-family: 'IBM Plex Sans KR', 'Malgun Gothic', sans-serif; color: #142f4d; }\n"
            + "</style></head><body>" + (html || "") + "</body></html>";
    }

    function contentHeight(doc) {
        var body = doc.body;
        var root = doc.documentElement;
        if (!body || !root) {
            return 48;
        }
        var height = Math.max(body.scrollHeight, body.offsetHeight, root.scrollHeight, root.offsetHeight);
        var last = body.lastElementChild;
        if (last) {
            var rect = last.getBoundingClientRect();
            var bottom = rect.bottom + (doc.defaultView ? doc.defaultView.pageYOffset : 0);
            if (bottom > height) {
                height = bottom;
            }
        }
        return Math.max(Math.ceil(height), 48);
    }

    function resize(iframe) {
        if (!iframe) {
            return;
        }
        try {
            var doc = iframe.contentDocument;
            if (!doc || iframe.clientWidth < 8) {
                return;
            }
            iframe.style.height = "0px";
            iframe.style.height = contentHeight(doc) + "px";
        } catch (e) {
            iframe.style.height = "240px";
        }
    }

    function clearWatch(host) {
        if (host && typeof host._marketCardCleanup === "function") {
            host._marketCardCleanup();
            host._marketCardCleanup = null;
        }
    }

    function watch(host, iframe) {
        var timer = null;
        var width = iframe.clientWidth;
        var frameObserver = null;
        var bodyObserver = null;

        function schedule() {
            global.clearTimeout(timer);
            timer = global.setTimeout(function () {
                resize(iframe);
            }, 16);
        }

        function onResize() {
            schedule();
        }

        iframe.addEventListener("load", schedule);
        global.addEventListener("resize", onResize);

        if (global.ResizeObserver) {
            frameObserver = new ResizeObserver(function () {
                var next = iframe.clientWidth;
                if (next !== width) {
                    width = next;
                    schedule();
                }
            });
            frameObserver.observe(iframe);
            try {
                var doc = iframe.contentDocument;
                if (doc && doc.body) {
                    bodyObserver = new ResizeObserver(schedule);
                    bodyObserver.observe(doc.body);
                }
            } catch (e) {}
        }

        try {
            var inner = iframe.contentDocument;
            if (inner) {
                Array.prototype.forEach.call(inner.images || [], function (img) {
                    img.addEventListener("load", schedule);
                    img.addEventListener("error", schedule);
                });
                if (inner.fonts && inner.fonts.ready) {
                    inner.fonts.ready.then(schedule).catch(function () {});
                }
            }
        } catch (e) {}

        resize(iframe);
        global.requestAnimationFrame(schedule);
        global.setTimeout(schedule, 80);
        global.setTimeout(schedule, 280);

        host._marketCardCleanup = function () {
            global.clearTimeout(timer);
            global.removeEventListener("resize", onResize);
            if (frameObserver) {
                frameObserver.disconnect();
            }
            if (bodyObserver) {
                bodyObserver.disconnect();
            }
        };
    }

    function mount(host, html) {
        if (!host) {
            return;
        }
        clearWatch(host);
        host.innerHTML = "";
        var iframe = document.createElement("iframe");
        iframe.className = "market-card-frame";
        iframe.setAttribute("sandbox", "allow-same-origin");
        iframe.setAttribute("referrerpolicy", "no-referrer");
        iframe.setAttribute("scrolling", "no");
        iframe.setAttribute("title", "시황 카드");
        iframe.srcdoc = documentHtml(html);
        host.appendChild(iframe);
        iframe.addEventListener("load", function () {
            watch(host, iframe);
        });
    }

    global.MarketCardFrame = { mount: mount, resize: resize };
})(window);
