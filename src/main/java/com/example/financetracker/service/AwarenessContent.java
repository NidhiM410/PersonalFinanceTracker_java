package com.example.financetracker.service;

import com.example.financetracker.model.AwarenessTopic;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AwarenessContent {

    public static final String ALL_CATEGORIES = "All Categories";

    private static final String GOVT = "Government Savings Schemes";
    private static final String KERALA = "Kerala Savings Options";
    private static final String INVEST = "Investments";
    private static final String BANKING = "Banking & Insurance";
    private static final String MONEY = "Money Management";
    private static final String SAFETY = "Safety & Fraud Awareness";

    private static final List<AwarenessTopic> TOPICS = List.of(

            // ---------- GOVERNMENT SAVINGS SCHEMES ----------
            new AwarenessTopic("Post Office Savings Account", GOVT,
                    "A basic savings account offered by India Post. It is a safe place to keep money "
                            + "and is especially useful in areas where bank branches are far away.",
                    List.of("Can be opened at any post office with a small minimum deposit.",
                            "Backed by the Government of India, so your money is very safe.",
                            "A good first step for people who do not have a bank account."),
                    "indiapost.gov.in"),

            new AwarenessTopic("Post Office Recurring Deposit (RD)", GOVT,
                    "A scheme where you deposit a fixed amount every month for 5 years and receive "
                            + "the total amount with interest at the end. Great for building a saving habit.",
                    List.of("Monthly deposits can start from as little as Rs. 100.",
                            "The deposit period is 5 years.",
                            "A loan against the deposit is available after making regular deposits for a year.",
                            "Ideal for students and people with small, regular incomes."),
                    "indiapost.gov.in"),

            new AwarenessTopic("Post Office Time Deposit", GOVT,
                    "Similar to a bank fixed deposit. You deposit a lump sum once and earn interest "
                            + "for a fixed period.",
                    List.of("Available for 1, 2, 3, or 5 years.",
                            "The 5-year deposit qualifies for a tax deduction under Section 80C.",
                            "Safe and predictable, since it is government-backed."),
                    "indiapost.gov.in"),

            new AwarenessTopic("National Savings Certificate (NSC)", GOVT,
                    "A 5-year government savings certificate available at post offices. "
                            + "You invest once and receive the amount with interest after 5 years.",
                    List.of("Minimum investment is Rs. 1,000, with no upper limit.",
                            "Qualifies for a tax deduction under Section 80C.",
                            "Low risk, since it is backed by the government."),
                    "indiapost.gov.in"),

            new AwarenessTopic("Public Provident Fund (PPF)", GOVT,
                    "A long-term, government-backed savings scheme with a 15-year lock-in period. "
                            + "One of the safest ways to build savings for the future.",
                    List.of("You can invest between Rs. 500 and Rs. 1.5 lakh per year.",
                            "The interest earned and the maturity amount are tax-free.",
                            "Partial withdrawals and loans are allowed after a few years.",
                            "Can be extended in blocks of 5 years after maturity."),
                    "indiapost.gov.in"),

            new AwarenessTopic("Sukanya Samriddhi Yojana (SSY)", GOVT,
                    "A savings scheme for the education and future of a girl child. Parents or "
                            + "guardians can open it for a daughter below 10 years of age.",
                    List.of("Deposits range from Rs. 250 to Rs. 1.5 lakh per year.",
                            "Deposits are made for 15 years, and the account matures after 21 years.",
                            "Offers tax benefits and is fully government-backed."),
                    "indiapost.gov.in"),

            new AwarenessTopic("Senior Citizens Savings Scheme (SCSS)", GOVT,
                    "A safe savings scheme for people aged 60 and above that pays interest "
                            + "regularly, providing a steady income after retirement.",
                    List.of("The deposit period is 5 years and can be extended.",
                            "Interest is paid out every quarter.",
                            "You can deposit up to Rs. 30 lakh."),
                    "indiapost.gov.in"),

            // ---------- KERALA ----------
            new AwarenessTopic("KSFE Chitty", KERALA,
                    "KSFE (Kerala State Financial Enterprises) is a company owned by the Government "
                            + "of Kerala. Its chitty scheme combines regular saving with the option to "
                            + "receive money early when you need it.",
                    List.of("Members pay a fixed instalment every month.",
                            "Each month, one member receives the prize amount through an auction.",
                            "Registered under the Chit Funds Act, which makes it safer than private chit funds.",
                            "KSFE also offers loans and deposit schemes."),
                    "ksfe.com"),

            // ---------- INVESTMENTS ----------
            new AwarenessTopic("Mutual Funds and SIP", INVEST,
                    "A mutual fund pools money from many people and invests it in shares, bonds, or "
                            + "both. A SIP (Systematic Investment Plan) lets you invest a fixed amount "
                            + "every month.",
                    List.of("SIPs can often be started with as little as Rs. 500 per month.",
                            "Returns are market-linked, so the value can go up or down.",
                            "Equity funds suit long-term goals of 5 years or more.",
                            "Mutual funds are regulated by SEBI. Complete your KYC before investing."),
                    "amfiindia.com"),

            // ---------- BANKING & INSURANCE ----------
            new AwarenessTopic("Bank Fixed Deposits (FD)", BANKING,
                    "You deposit a lump sum in a bank for a fixed period and earn a fixed interest rate. "
                            + "One of the most common and low-risk ways to save.",
                    List.of("Deposits up to Rs. 5 lakh per depositor per bank are insured by DICGC.",
                            "Breaking an FD early usually means a small penalty on interest.",
                            "Good for money you won't need for a fixed period."),
                    "dicgc.org.in"),

            new AwarenessTopic("Health and Life Insurance", BANKING,
                    "Insurance protects you and your family from large, unexpected costs. "
                            + "Health insurance covers hospital bills, and term life insurance supports "
                            + "your family if something happens to you.",
                    List.of("Buy health insurance early, when premiums are lower.",
                            "Term insurance gives high cover at a low cost.",
                            "Insurance is protection, not an investment. Avoid mixing the two.",
                            "Insurance companies in India are regulated by IRDAI."),
                    "irdai.gov.in"),

            // ---------- MONEY MANAGEMENT ----------
            new AwarenessTopic("The 50/30/20 Budget Rule", MONEY,
                    "A simple way to divide your income: 50% for needs, 30% for wants, and 20% "
                            + "for savings.",
                    List.of("Needs: rent, bills, groceries, transport.",
                            "Wants: shopping, eating out, entertainment.",
                            "Savings: emergency fund, savings schemes, investments.",
                            "Save first when you receive income, then spend what remains."),
                    "General budgeting guideline"),

            new AwarenessTopic("Emergency Fund", MONEY,
                    "Money kept aside only for emergencies like medical bills, job loss, or urgent "
                            + "repairs, so you don't have to borrow at high interest.",
                    List.of("Aim for 3 to 6 months of your expenses.",
                            "Keep it somewhere safe and easy to access, like a savings account or FD.",
                            "Refill it after you use it."),
                    "General financial guideline"),

            new AwarenessTopic("Credit Score and Loans", MONEY,
                    "A credit score (like CIBIL) is a number from 300 to 900 that shows how reliably "
                            + "you repay loans. A good score makes it easier to get loans at lower interest.",
                    List.of("Always pay EMIs and credit card bills on time.",
                            "Paying only the minimum on a credit card leads to very high interest.",
                            "You can get a free credit report once a year from each credit bureau.",
                            "Avoid taking loans for non-essential spending."),
                    "rbi.gov.in"),

            // ---------- SAFETY ----------
            new AwarenessTopic("UPI and Online Fraud Safety", SAFETY,
                    "Online payment frauds are common. Knowing a few simple rules protects your money.",
                    List.of("Never share your OTP, UPI PIN, CVV, or passwords with anyone.",
                            "You never need to enter your UPI PIN to receive money.",
                            "Don't click unknown links or install apps a caller asks you to install.",
                            "If you are cheated, call the cybercrime helpline 1930 immediately or "
                                    + "report at cybercrime.gov.in."),
                    "cybercrime.gov.in"),

            new AwarenessTopic("Avoiding Investment Scams", SAFETY,
                    "Fake schemes promise unusually high or guaranteed returns to attract people, "
                            + "then disappear with their money.",
                    List.of("Be careful of 'guaranteed high returns' or 'double your money' offers.",
                            "Be suspicious if you are pressured to recruit others or invest quickly.",
                            "Only use chit funds and companies registered with the proper authorities.",
                            "Report suspicious deposit schemes on the RBI Sachet portal."),
                    "sachet.rbi.org.in")
    );

    public static List<AwarenessTopic> getAllTopics() {
        return TOPICS;
    }

    // "All Categories" first, then each category once, in the order they appear above
    public static List<String> getCategories() {
        Set<String> unique = new LinkedHashSet<>();
        for (AwarenessTopic topic : TOPICS) {
            unique.add(topic.getCategory());
        }
        List<String> categories = new ArrayList<>();
        categories.add(ALL_CATEGORIES);
        categories.addAll(unique);
        return categories;
    }

    public static List<AwarenessTopic> search(String query, String category) {
        List<AwarenessTopic> results = new ArrayList<>();
        String q = query == null ? "" : query.trim();

        for (AwarenessTopic topic : TOPICS) {
            boolean categoryMatches = category == null
                    || category.equals(ALL_CATEGORIES)
                    || topic.getCategory().equals(category);
            boolean textMatches = q.isEmpty() || topic.matches(q);

            if (categoryMatches && textMatches) {
                results.add(topic);
            }
        }
        return results;
    }
}