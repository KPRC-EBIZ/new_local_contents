package kr.or.kprc.local.common.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.or.kprc.local.cardnews.service.CardNewsService;
import kr.or.kprc.local.common.feed.ScreenFeedService;
import kr.or.kprc.local.notice.service.NoticeService;
import kr.or.kprc.local.price.service.PriceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** 화면 경로를 shell 템플릿으로 연다. 잘못된 경로·없는 공지는 404. */
@Controller
public class ShellController {

    private final NoticeService notices;
    private final CardNewsService cardNews;
    private final PriceService prices;
    private final ScreenFeedService screenFeed;

    public ShellController(NoticeService notices, CardNewsService cardNews, PriceService prices,
                           ScreenFeedService screenFeed) {
        this.notices = notices;
        this.cardNews = cardNews;
        this.prices = prices;
        this.screenFeed = screenFeed;
    }

    @GetMapping({
            "/", "/home", "/prices", "/prices/trend/{itemId}",
            "/regional", "/living", "/market", "/ads",
            "/notices", "/notices/{noticeId}",
            "/bids", "/bids/{branchId}",
            "/analysis", "/analysis/{itemId}", "/analysis/{itemId}/{section}",
            "/branches/{branchId}", "/branches/{branchId}/{section}"
    })
    /** route 키와 피드·목록을 모델에 넣는다. */
    public String page(HttpServletRequest request, HttpServletResponse response, Model model,
                       @PathVariable(required = false) String noticeId,
                       @PathVariable(required = false) String branchId,
                       @PathVariable(required = false) String itemId,
                       @PathVariable(required = false) String section) {
        String route = ShellRoutes.toRouteKey(request.getServletPath());
        // 알 수 없는 경로이거나 route 키에 허용 밖 문자가 있으면 404
        if (route == null || !route.matches("[A-Za-z0-9-]+")) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("status", 404);
            return "error";
        }
        // 공지 상세인데 그 번호가 없으면 404
        if (noticeId != null && notices.findByIndex(Integer.parseInt(noticeId)).isEmpty()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("status", 404);
            return "error";
        }
        model.addAttribute("route", route);
        model.addAttribute("screenFeedJson", screenFeed.json());
        model.addAttribute("notices", notices.findAll());
        model.addAttribute("cardNews", cardNews.findAll());
        model.addAttribute("priceItems", prices.workbookItems());
        model.addAttribute("branchId", ShellRoutes.branchId(route));
        model.addAttribute("itemId", itemId);
        model.addAttribute("section", section);
        model.addAttribute("branchParam", branchId);
        return "shell";
    }
}
