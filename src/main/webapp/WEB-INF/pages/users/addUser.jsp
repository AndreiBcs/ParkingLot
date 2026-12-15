<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="editing" value="${not empty editedUser}"/>
<c:set var="title" value="${editing ? 'Edit User' : 'Add User'}"/>
<t:pageTemplate pageTitle="${title}">
    <h1>${title}</h1>
    <form class="needs-validation" novalidate method="POST"
          action="${pageContext.request.contextPath}${editing ? '/EditUser' : '/AddUser'}">
        <c:if test="${editing}">
            <input type="hidden" name="id" value="${editedUser.id}">
        </c:if>

        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="username">Username</label>
                <input type="text" class="form-control"
                       id="username" name="username"
                       maxlength="100" value="<c:out value='${editedUser.username}'/>" required>
                <div class="invalid-feedback">
                    Username is required.
                </div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="email">Email</label>
                <input type="email" class="form-control"
                       id="email" name="email"
                       maxlength="100" value="<c:out value='${editedUser.email}'/>" required>
                <div class="invalid-feedback">
                    Email is required.
                </div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="password">Password</label>
                <input type="password" class="form-control"
                       id="password" name="password"
                       autocomplete="new-password" ${editing ? '' : 'required'}>
                <c:if test="${editing}">
                    <small>Leave blank to keep the current password.</small>
                </c:if>
                <div class="invalid-feedback">
                    Password is required.
                </div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="user_groups">Groups</label>
                <select class="custom-select d-block w-100"
                        id="user_groups" name="user_groups" multiple>
                    <c:forEach var="user_group" items="${userGroups}">
                        <option value="${user_group}" ${editing and selectedGroups.contains(user_group) ? 'selected' : ''}>${user_group}</option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <hr class="mb-4">

        <button class="btn btn-primary btn-lg btn-block" type="submit">
            Save
        </button>
    </form>
</t:pageTemplate>
