package services;

import dao.MembersDao;
import modules.Member;

import java.util.List;

public class MembersService {
    private final MembersDao dao = new MembersDao();

    public int bulkInsert(int bookingId, List<Member> members) throws Exception {
        return dao.bulkInsert(bookingId, members);
    }
}
