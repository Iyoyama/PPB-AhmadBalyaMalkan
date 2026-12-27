import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:student_dashboard/main.dart';

Future<void> _completeLogin(WidgetTester tester) async {
  const profileFields = {
    'student-name': 'Budi Santoso',
    'student-nim': '12345678',
    'student-class': 'PPB M',
    'student-program': 'Rekayasa Perangkat Lunak',
  };

  for (final entry in profileFields.entries) {
    final field = find.byKey(ValueKey(entry.key));
    await tester.ensureVisible(field);
    await tester.enterText(field, entry.value);
  }

  final submitButton = find.byKey(const ValueKey('login-submit'));
  await tester.ensureVisible(submitButton);
  await tester.tap(submitButton);
  await tester.pumpAndSettle();
}

void main() {
  testWidgets('login requires all student details', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(const StudentDashboardApp());
    expect(find.text('Pilih foto'), findsOneWidget);

    final submitButton = find.byKey(const ValueKey('login-submit'));
    await tester.ensureVisible(submitButton);
    await tester.tap(submitButton);
    await tester.pumpAndSettle();

    expect(find.text('Wajib diisi'), findsNWidgets(4));
    expect(find.text('Student Dashboard'), findsOneWidget);
  });

  testWidgets('login profile appears on dashboard and profile tab', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(const StudentDashboardApp());
    await _completeLogin(tester);

    expect(find.text('Budi Santoso'), findsOneWidget);
    expect(find.text('NIM 12345678'), findsOneWidget);
    expect(find.text('PPB M'), findsOneWidget);
    expect(find.text('Rekayasa Perangkat Lunak'), findsOneWidget);

    await tester.tap(find.text('Profile'));
    await tester.pumpAndSettle();
    expect(find.text('Budi Santoso'), findsOneWidget);
    expect(find.text('12345678'), findsOneWidget);
  });

  testWidgets('counter increments, decrements, and resets', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(const StudentDashboardApp());
    await _completeLogin(tester);
    await tester.scrollUntilVisible(
      find.byIcon(Icons.add),
      200,
      scrollable: find
          .descendant(
            of: find.byType(SingleChildScrollView),
            matching: find.byType(Scrollable),
          )
          .first,
    );
    expect(find.text('0'), findsOneWidget);

    await tester.tap(find.byIcon(Icons.add));
    await tester.pump();
    expect(find.text('1'), findsOneWidget);

    await tester.tap(find.byIcon(Icons.remove));
    await tester.pump();
    expect(find.text('0'), findsOneWidget);

    await tester.tap(find.byIcon(Icons.remove));
    await tester.pump();
    expect(find.text('-1'), findsNothing);

    await tester.tap(find.byIcon(Icons.add));
    await tester.pump();
    await tester.tap(find.byIcon(Icons.refresh));
    await tester.pump();
    expect(find.text('0'), findsOneWidget);
  });

  testWidgets('bottom navigation opens courses and profile', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(const StudentDashboardApp());
    await _completeLogin(tester);

    await tester.tap(find.text('Courses').last);
    await tester.pumpAndSettle();
    expect(find.text('Pemrograman Mobile'), findsOneWidget);

    await tester.tap(find.text('Profile'));
    await tester.pumpAndSettle();
    expect(find.text('12345678'), findsOneWidget);
    expect(find.text('Budi Santoso'), findsOneWidget);
  });

  testWidgets('learning menu opens a detail page', (WidgetTester tester) async {
    await tester.pumpWidget(const StudentDashboardApp());
    await _completeLogin(tester);
    await tester.scrollUntilVisible(
      find.text('Flutter'),
      250,
      scrollable: find
          .descendant(
            of: find.byType(SingleChildScrollView),
            matching: find.byType(Scrollable),
          )
          .first,
    );
    await tester.tap(find.text('Flutter').last);
    await tester.pumpAndSettle();

    expect(find.text('Apa itu Flutter'), findsOneWidget);
  });
}
