package springMvc.service;


import org.springframework.stereotype.Service;

@Service
public class SqlService {

    public String getFinalQuery(String regNo) {

        String digits = regNo.replaceAll("\\D", "");
        int lastTwo = Integer.parseInt(digits.substring(digits.length() - 2));

        if (lastTwo % 2 == 0) {
            return question2();
        } else {
            return question1();
        }
    }

    private String question1() {
        return "SELECT d.DEPARTMENT_NAME, t.salary AS SALARY, CONCAT(e.FIRST_NAME,' ',e.LAST_NAME) AS EMPLOYEE_NAME, TIMESTAMPDIFF(YEAR,e.DOB,CURDATE()) AS AGE FROM (SELECT e.EMP_ID, e.DEPARTMENT, SUM(p.AMOUNT) AS salary FROM EMPLOYEE e JOIN PAYMENTS p ON e.EMP_ID=p.EMP_ID WHERE DAY(p.PAYMENT_TIME)<>1 GROUP BY e.EMP_ID,e.DEPARTMENT) t JOIN EMPLOYEE e ON t.EMP_ID=e.EMP_ID JOIN DEPARTMENT d ON t.DEPARTMENT=d.DEPARTMENT_ID WHERE t.salary=(SELECT MAX(t2.salary) FROM (SELECT e2.EMP_ID, e2.DEPARTMENT, SUM(p2.AMOUNT) AS salary FROM EMPLOYEE e2 JOIN PAYMENTS p2 ON e2.EMP_ID=p2.EMP_ID WHERE DAY(p2.PAYMENT_TIME)<>1 GROUP BY e2.EMP_ID,e2.DEPARTMENT) t2 WHERE t2.DEPARTMENT=t.DEPARTMENT);";
    }


    private String question2() {
        return "SELECT d.DEPARTMENT_NAME, ROUND(AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())), 2) AS AVERAGE_AGE, SUBSTRING_INDEX(GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) ORDER BY e.EMP_ID SEPARATOR ', '), ', ', 10) AS EMPLOYEE_LIST FROM EMPLOYEE e JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID WHERE p.AMOUNT > 70000 GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME ORDER BY d.DEPARTMENT_ID DESC;\r\n"
        		+ "";

    }
}
