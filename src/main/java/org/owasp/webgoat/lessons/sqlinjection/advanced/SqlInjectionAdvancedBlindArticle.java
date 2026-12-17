/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.sqlinjection.advanced;

import java.sql.SQLException;
import org.owasp.webgoat.container.LessonDataSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The stock check of the shop in the blind SQL injection assignment. The article id is validated
 * and sent as a parameter of a prepared statement, so it is never interpreted as SQL.
 */
@RestController
public class SqlInjectionAdvancedBlindArticle {

  record Stock(boolean inStock) {}

  private final LessonDataSource dataSource;

  public SqlInjectionAdvancedBlindArticle(LessonDataSource dataSource) {
    this.dataSource = dataSource;
  }

  @GetMapping("/SqlInjectionAdvanced/blind/article")
  public Stock inStock(@RequestParam String id) {
    if (!id.matches("\\d{1,9}")) {
      return new Stock(false);
    }
    var query = "SELECT name FROM articles WHERE in_stock = true AND article_id = ?";
    try (var connection = dataSource.getConnection();
        var statement = connection.prepareStatement(query)) {
      statement.setInt(1, Integer.parseInt(id));
      try (var resultSet = statement.executeQuery()) {
        return new Stock(resultSet.next());
      }
    } catch (SQLException e) {
      return new Stock(false);
    }
  }
}
