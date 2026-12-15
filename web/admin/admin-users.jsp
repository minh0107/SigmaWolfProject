<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Quản lý người dùng | SigmaWolf</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
<style>
*{box-sizing:border-box}body{margin:0;background:#f4f6fb;color:#202536;font-family:Inter,Arial,sans-serif}
.page{max-width:1180px;margin:38px auto;padding:0 20px 50px}.top{display:flex;justify-content:space-between;align-items:center;gap:16px;margin-bottom:24px}
h1{font-size:28px;margin:0 0 7px}.sub{color:#778198;font-size:13px}.panel{background:white;border:1px solid #e8edf5;border-radius:15px;padding:22px;margin-bottom:20px;box-shadow:0 8px 28px #26395b0a}
.toolbar{display:flex;gap:10px;flex-wrap:wrap;align-items:center}.toolbar input{flex:1;min-width:220px}
input,select{width:100%;padding:11px 12px;border:1px solid #dce2ed;border-radius:8px;font:inherit;font-size:13px;background:#fff}
.field{display:grid;gap:7px}.field label{font-size:12px;font-weight:700;color:#5f6b80}
.grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:14px;margin-top:15px}
.btn{display:inline-flex;align-items:center;justify-content:center;border:0;border-radius:8px;padding:10px 14px;font:600 12px Inter;cursor:pointer;text-decoration:none;white-space:nowrap;background:#315ee7;color:#fff}
.btn.gray{background:#edf1f7;color:#46536a}.btn.red{background:#fff0f0;color:#c33d48}.btn.green{background:#eaf8f0;color:#16834b}
.table-wrap{overflow-x:auto}table{width:100%;border-collapse:collapse;min-width:850px}th,td{text-align:left;padding:13px 12px;border-bottom:1px solid #edf0f5;font-size:12px}th{color:#7c879b;font-weight:700;background:#fafbfe}
.name{font-weight:700;color:#273249}.muted{color:#8993a6}.pill{display:inline-block;padding:5px 9px;border-radius:20px;font-size:10px;font-weight:800;background:#edf2ff;color:#315ee7}
.pill.off{background:#fff0f0;color:#c33d48}.actions{display:flex;gap:7px;align-items:center}.actions form{margin:0}.alert{padding:11px 13px;border-radius:8px;background:#fff2f0;color:#b53b32;font-size:13px;margin-bottom:14px}
.ok{background:#eaf8f0;color:#16834b}.empty{text-align:center;color:#8b95a8;padding:30px}
@media(max-width:650px){.grid{grid-template-columns:1fr}.top{align-items:flex-start;flex-direction:column}.panel{padding:16px}}
</style>
</head>
<body>
<div class="page">
 <div class="top">
  <div><h1>Quản lý người dùng</h1><div class="sub">Quản lý tài khoản, vai trò và trạng thái thành viên</div></div>
  <a class="btn gray" href="${pageContext.request.contextPath}/admin/dashboard">← Trang quản trị</a>
 </div>

 <c:if test="${not empty error}"><div class="alert">${error}</div></c:if>
 <c:if test="${param.success == '1'}"><div class="alert ok">Thao tác đã được thực hiện thành công.</div></c:if>

 <section class="panel">
  <h3 style="margin:0 0 14px;font-size:16px"><c:choose><c:when test="${not empty editingUser}">Cập nhật người dùng #${editingUser.userId}</c:when><c:otherwise>Thêm người dùng mới</c:otherwise></c:choose></h3>
  <form method="post" action="${pageContext.request.contextPath}/admin/users">
   <input type="hidden" name="action" value="${not empty editingUser ? 'update' : 'create'}">
   <c:if test="${not empty editingUser}"><input type="hidden" name="userId" value="${editingUser.userId}"></c:if>
   <div class="grid">
    <div class="field"><label>Họ và tên</label><input name="fullName" maxlength="100" required value="${editingUser.fullName}"></div>
    <div class="field"><label>Email</label><input type="email" name="email" maxlength="255" required value="${editingUser.email}"></div>
    <div class="field"><label>Số điện thoại</label><input name="phone" maxlength="20" value="${editingUser.phone}" placeholder="0901234567"></div>
    <div class="field"><label>Vai trò</label>
     <select name="role">
      <option value="CUSTOMER" ${empty editingUser or editingUser.role == 'CUSTOMER' ? 'selected' : ''}>CUSTOMER</option>
      <option value="ADMIN" ${editingUser.role == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
     </select>
    </div>
    <c:if test="${empty editingUser}">
     <div class="field"><label>Mật khẩu khởi tạo</label><input type="password" name="password" minlength="8" maxlength="128" required autocomplete="new-password"></div>
    </c:if>
   </div>
   <div style="display:flex;gap:9px;margin-top:17px">
    <button class="btn" type="submit">${not empty editingUser ? 'Lưu thay đổi' : 'Thêm người dùng'}</button>
    <c:if test="${not empty editingUser}"><a class="btn gray" href="${pageContext.request.contextPath}/admin/users">Hủy</a></c:if>
   </div>
  </form>
 </section>

 <section class="panel">
  <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/users">
   <input name="q" value="${keyword}" placeholder="Tìm theo tên, email hoặc số điện thoại...">
   <button class="btn" type="submit">Tìm kiếm</button>
   <a class="btn gray" href="${pageContext.request.contextPath}/admin/users">Xóa lọc</a>
  </form>
  <div class="table-wrap" style="margin-top:18px">
   <table>
    <thead><tr><th>ID</th><th>Người dùng</th><th>Email / Điện thoại</th><th>Vai trò</th><th>Trạng thái</th><th>Ngày tạo</th><th>Thao tác</th></tr></thead>
    <tbody>
     <c:forEach var="u" items="${users}">
      <tr>
       <td>${u.userId}</td>
       <td><div class="name">${u.fullName}</div></td>
       <td>${u.email}<div class="muted" style="margin-top:5px">${u.phone}</div></td>
       <td><span class="pill">${u.role}</span></td>
       <td><c:choose><c:when test="${u.status}"><span class="pill">Hoạt động</span></c:when><c:otherwise><span class="pill off">Đã khóa</span></c:otherwise></c:choose></td>
       <td class="muted">${u.created_at}</td>
       <td><div class="actions">
        <a class="btn gray" href="${pageContext.request.contextPath}/admin/users?edit=${u.userId}">Sửa</a>
        <c:choose>
         <c:when test="${u.status}">
          <form method="post" action="${pageContext.request.contextPath}/admin/users" onsubmit="return confirm('Khóa tài khoản này? Dữ liệu sẽ được giữ lại.');">
           <input type="hidden" name="action" value="softDelete"><input type="hidden" name="userId" value="${u.userId}">
           <button class="btn red" type="submit">Xóa</button>
          </form>
         </c:when>
         <c:otherwise>
          <form method="post" action="${pageContext.request.contextPath}/admin/users" onsubmit="return confirm('Khôi phục tài khoản này?');">
           <input type="hidden" name="action" value="restore"><input type="hidden" name="userId" value="${u.userId}">
           <button class="btn green" type="submit">Khôi phục</button>
          </form>
         </c:otherwise>
        </c:choose>
       </div></td>
      </tr>
     </c:forEach>
     <c:if test="${empty users}"><tr><td colspan="7" class="empty">Không tìm thấy người dùng.</td></tr></c:if>
    </tbody>
   </table>
  </div>
 </section>
</div>
</body>
</html>
