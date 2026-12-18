package kr.or.kprc.local.board;

/** 수신 JSON이 공지·카드 형식이 아닐 때 던지는 예외. */
public class LocalBoardFormatException extends RuntimeException {

    /** 형식 오류 메시지를 담는다. */
    public LocalBoardFormatException(String message) {
        super(message);
    }
}
