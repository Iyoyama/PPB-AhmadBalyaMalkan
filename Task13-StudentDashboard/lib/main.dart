import 'package:flutter/services.dart';
import 'package:image_picker/image_picker.dart';
import 'package:material_ui/material_ui.dart';

const Color primaryBlue = Color(0xFF529AFF);
const Color darkBlue = Color(0xFF0B2B6C);
const Color pageBackground = Color(0xFFF8FAFF);

class StudentProfile {
  const StudentProfile({
    required this.name,
    required this.nim,
    required this.studentClass,
    required this.program,
    required this.photoBytes,
  });

  final String name;
  final String nim;
  final String studentClass;
  final String program;
  final Uint8List? photoBytes;

  String get initials {
    final trimmedName = name.trim();
    return trimmedName.isEmpty ? 'S' : trimmedName[0].toUpperCase();
  }
}

void main() {
  runApp(const StudentDashboardApp());
}

class StudentDashboardApp extends StatelessWidget {
  const StudentDashboardApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Student Dashboard',
      theme: ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(seedColor: primaryBlue),
        scaffoldBackgroundColor: pageBackground,
        fontFamily: 'Roboto',
      ),
      home: const LoginPage(),
    );
  }
}

class LoginPage extends StatefulWidget {
  const LoginPage({super.key});

  @override
  State<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends State<LoginPage> {
  final _formKey = GlobalKey<FormState>();
  final _nameController = TextEditingController();
  final _nimController = TextEditingController();
  final _classController = TextEditingController();
  final _programController = TextEditingController();
  final _imagePicker = ImagePicker();
  Uint8List? _photoBytes;
  bool _isPickingPhoto = false;

  @override
  void dispose() {
    _nameController.dispose();
    _nimController.dispose();
    _classController.dispose();
    _programController.dispose();
    super.dispose();
  }

  Future<void> _pickPhoto() async {
    setState(() {
      _isPickingPhoto = true;
    });

    try {
      final image = await _imagePicker.pickImage(
        source: ImageSource.gallery,
        imageQuality: 85,
      );
      if (image == null || !mounted) return;

      final bytes = await image.readAsBytes();
      if (!mounted) return;
      setState(() {
        _photoBytes = bytes;
      });
    } on PlatformException {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Foto tidak dapat dibuka. Coba lagi.')),
      );
    } finally {
      if (mounted) {
        setState(() {
          _isPickingPhoto = false;
        });
      }
    }
  }

  void _submit() {
    if (!_formKey.currentState!.validate()) return;

    final profile = StudentProfile(
      name: _nameController.text.trim(),
      nim: _nimController.text.trim(),
      studentClass: _classController.text.trim(),
      program: _programController.text.trim(),
      photoBytes: _photoBytes,
    );
    Navigator.of(context).pushReplacement(
      MaterialPageRoute<void>(builder: (_) => MainShell(profile: profile)),
    );
  }

  String? _requiredField(String? value) {
    if (value == null || value.trim().isEmpty) return 'Wajib diisi';
    return null;
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 480),
              child: Form(
                key: _formKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    const Icon(
                      Icons.school_rounded,
                      size: 58,
                      color: primaryBlue,
                    ),
                    const SizedBox(height: 12),
                    const Text(
                      'Student Dashboard',
                      textAlign: TextAlign.center,
                      style: TextStyle(
                        color: darkBlue,
                        fontSize: 28,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    const SizedBox(height: 6),
                    const Text(
                      'Lengkapi profil mahasiswa untuk melanjutkan',
                      textAlign: TextAlign.center,
                      style: TextStyle(color: Colors.blueGrey, fontSize: 15),
                    ),
                    const SizedBox(height: 28),
                    Center(
                      child: Column(
                        children: [
                          CircleAvatar(
                            radius: 54,
                            backgroundColor: const Color(0xFFDCEEFF),
                            backgroundImage: _photoBytes == null
                                ? null
                                : MemoryImage(_photoBytes!),
                            child: _photoBytes == null
                                ? const Icon(
                                    Icons.person,
                                    size: 54,
                                    color: primaryBlue,
                                  )
                                : null,
                          ),
                          const SizedBox(height: 10),
                          OutlinedButton.icon(
                            key: const ValueKey('photo-picker'),
                            onPressed: _isPickingPhoto ? null : _pickPhoto,
                            icon: _isPickingPhoto
                                ? const SizedBox(
                                    width: 18,
                                    height: 18,
                                    child: CircularProgressIndicator(
                                      strokeWidth: 2,
                                    ),
                                  )
                                : const Icon(Icons.photo_library_outlined),
                            label: Text(
                              _isPickingPhoto ? 'Memuat foto...' : 'Pilih foto',
                            ),
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(height: 22),
                    _profileField(
                      keyName: 'student-name',
                      label: 'Nama',
                      icon: Icons.person_outline,
                      controller: _nameController,
                    ),
                    const SizedBox(height: 14),
                    _profileField(
                      keyName: 'student-nim',
                      label: 'NIM',
                      icon: Icons.badge_outlined,
                      controller: _nimController,
                    ),
                    const SizedBox(height: 14),
                    _profileField(
                      keyName: 'student-class',
                      label: 'Kelas',
                      icon: Icons.class_outlined,
                      controller: _classController,
                    ),
                    const SizedBox(height: 14),
                    _profileField(
                      keyName: 'student-program',
                      label: 'Program Studi',
                      icon: Icons.account_balance_outlined,
                      controller: _programController,
                    ),
                    const SizedBox(height: 24),
                    FilledButton.icon(
                      key: const ValueKey('login-submit'),
                      onPressed: _submit,
                      icon: const Icon(Icons.arrow_forward_rounded),
                      label: const Text('Masuk ke Dashboard'),
                      style: FilledButton.styleFrom(
                        minimumSize: const Size.fromHeight(54),
                        backgroundColor: primaryBlue,
                        foregroundColor: Colors.white,
                        textStyle: const TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.bold,
                        ),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(16),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _profileField({
    required String keyName,
    required String label,
    required IconData icon,
    required TextEditingController controller,
  }) {
    return TextFormField(
      key: ValueKey(keyName),
      controller: controller,
      validator: _requiredField,
      textCapitalization: TextCapitalization.words,
      decoration: InputDecoration(
        labelText: label,
        prefixIcon: Icon(icon),
        filled: true,
        fillColor: Colors.white,
        border: OutlineInputBorder(borderRadius: BorderRadius.circular(16)),
        enabledBorder: OutlineInputBorder(
          borderRadius: BorderRadius.circular(16),
          borderSide: const BorderSide(color: Color(0xFFDCE4EF)),
        ),
      ),
    );
  }
}

class MainShell extends StatefulWidget {
  const MainShell({super.key, required this.profile});

  final StudentProfile profile;

  @override
  State<MainShell> createState() => _MainShellState();
}

class _MainShellState extends State<MainShell> {
  int selectedIndex = 0;

  static const List<String> titles = [
    'Student Dashboard',
    'Courses',
    'Profile',
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: primaryBlue,
        foregroundColor: Colors.white,
        title: Text(
          titles[selectedIndex],
          style: const TextStyle(fontWeight: FontWeight.bold),
        ),
        actions: [
          IconButton(
            tooltip: 'Notifications',
            onPressed: () {
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('You are all caught up!')),
              );
            },
            icon: const Icon(Icons.notifications_none),
          ),
        ],
      ),
      body: SafeArea(
        child: IndexedStack(
          index: selectedIndex,
          children: [
            HomePage(profile: widget.profile),
            const CoursesPage(),
            ProfilePage(profile: widget.profile),
          ],
        ),
      ),
      bottomNavigationBar: NavigationBar(
        selectedIndex: selectedIndex,
        onDestinationSelected: (index) {
          setState(() {
            selectedIndex = index;
          });
        },
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.home_outlined),
            selectedIcon: Icon(Icons.home),
            label: 'Home',
          ),
          NavigationDestination(
            icon: Icon(Icons.menu_book_outlined),
            selectedIcon: Icon(Icons.menu_book),
            label: 'Courses',
          ),
          NavigationDestination(
            icon: Icon(Icons.person_outline),
            selectedIcon: Icon(Icons.person),
            label: 'Profile',
          ),
        ],
      ),
    );
  }
}

class HomePage extends StatefulWidget {
  const HomePage({super.key, required this.profile});

  final StudentProfile profile;

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  int counter = 0;
  bool isFavorite = false;

  void openPage(Widget page) {
    Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => page));
  }

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(20),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text(
            'Hello, Student!',
            style: TextStyle(
              fontSize: 30,
              fontWeight: FontWeight.bold,
              color: darkBlue,
            ),
          ),
          const SizedBox(height: 5),
          const Text(
            'Welcome to Mobile Programming',
            style: TextStyle(fontSize: 17, color: Colors.blueGrey),
          ),
          const SizedBox(height: 25),
          _buildStudentCard(),
          const SizedBox(height: 25),
          _buildCounterCard(),
          const SizedBox(height: 28),
          const Text(
            'Learning Menu',
            style: TextStyle(
              fontSize: 25,
              fontWeight: FontWeight.bold,
              color: darkBlue,
            ),
          ),
          const SizedBox(height: 18),
          GridView.count(
            crossAxisCount: 2,
            crossAxisSpacing: 15,
            mainAxisSpacing: 15,
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            childAspectRatio: 1.35,
            children: [
              _menuCard(
                icon: Icons.code,
                title: 'Flutter',
                color: const Color(0xFFDCEEFF),
                iconColor: Colors.blue,
                page: const FlutterPage(),
              ),
              _menuCard(
                icon: Icons.school,
                title: 'Courses',
                color: const Color(0xFFFFEFD9),
                iconColor: Colors.orange,
                page: const CoursesMenuPage(),
              ),
              _menuCard(
                icon: Icons.menu_book,
                title: 'Materials',
                color: const Color(0xFFDCF9DF),
                iconColor: Colors.green,
                page: const MaterialsPage(),
              ),
              _menuCard(
                icon: Icons.assignment,
                title: 'Assignments',
                color: const Color(0xFFEDE1FF),
                iconColor: Colors.deepPurple,
                page: const AssignmentsPage(),
              ),
              _menuCard(
                icon: Icons.grade,
                title: 'Grades',
                color: const Color(0xFFFFE0E6),
                iconColor: Colors.pink,
                page: const GradesPage(),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildStudentCard() {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        gradient: const LinearGradient(
          colors: [Color(0xFF0879F9), Color(0xFF0756D8)],
        ),
        borderRadius: BorderRadius.circular(24),
      ),
      child: Row(
        children: [
          CircleAvatar(
            radius: 38,
            backgroundColor: Colors.white,
            backgroundImage: widget.profile.photoBytes == null
                ? null
                : MemoryImage(widget.profile.photoBytes!),
            child: widget.profile.photoBytes == null
                ? Text(
                    widget.profile.initials,
                    style: const TextStyle(
                      color: primaryBlue,
                      fontSize: 32,
                      fontWeight: FontWeight.bold,
                    ),
                  )
                : null,
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  widget.profile.name,
                  style: TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                    color: Colors.white,
                  ),
                ),
                const SizedBox(height: 6),
                Text(
                  'NIM ${widget.profile.nim}',
                  style: const TextStyle(color: Colors.white),
                ),
                Text(
                  widget.profile.studentClass,
                  style: const TextStyle(color: Colors.white),
                ),
                Text(
                  widget.profile.program,
                  style: const TextStyle(color: Colors.white),
                ),
              ],
            ),
          ),
          IconButton(
            tooltip: isFavorite ? 'Remove favorite' : 'Add favorite',
            onPressed: () {
              setState(() {
                isFavorite = !isFavorite;
              });
            },
            icon: Icon(
              isFavorite ? Icons.favorite : Icons.favorite_border,
              color: Colors.white,
              size: 28,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildCounterCard() {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(22),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(24),
        border: Border.all(color: const Color(0xFFE0E7F2)),
        boxShadow: [
          BoxShadow(
            color: Colors.blue.withValues(alpha: 0.06),
            blurRadius: 15,
            offset: const Offset(0, 5),
          ),
        ],
      ),
      child: Column(
        children: [
          const Align(
            alignment: Alignment.centerLeft,
            child: Text(
              'Interactive Counter',
              style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold),
            ),
          ),
          const SizedBox(height: 15),
          Text(
            '$counter',
            style: const TextStyle(
              fontSize: 55,
              fontWeight: FontWeight.bold,
              color: primaryBlue,
            ),
          ),
          const SizedBox(height: 15),
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceEvenly,
            children: [
              _counterButton(
                icon: Icons.remove,
                label: 'Decrease',
                onPressed: () {
                  setState(() {
                    if (counter > 0) counter--;
                  });
                },
              ),
              _counterButton(
                icon: Icons.add,
                label: 'Increase',
                onPressed: () {
                  setState(() {
                    counter++;
                  });
                },
              ),
              _counterButton(
                icon: Icons.refresh,
                label: 'Reset',
                backgroundColor: const Color(0xFFDCEEFF),
                iconColor: primaryBlue,
                onPressed: () {
                  setState(() {
                    counter = 0;
                  });
                },
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _counterButton({
    required IconData icon,
    required String label,
    required VoidCallback onPressed,
    Color backgroundColor = const Color(0xFF0879F9),
    Color iconColor = Colors.white,
  }) {
    return SizedBox(
      width: 75,
      height: 55,
      child: ElevatedButton(
        onPressed: onPressed,
        style: ElevatedButton.styleFrom(
          backgroundColor: backgroundColor,
          foregroundColor: iconColor,
          elevation: 0,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(18),
          ),
        ),
        child: Icon(icon, size: 27, semanticLabel: label),
      ),
    );
  }

  Widget _menuCard({
    required IconData icon,
    required String title,
    required Color color,
    required Color iconColor,
    required Widget page,
  }) {
    return Card(
      elevation: 0,
      color: color,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(22)),
      child: InkWell(
        borderRadius: BorderRadius.circular(22),
        onTap: () => openPage(page),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, size: 42, color: iconColor),
            const SizedBox(height: 10),
            Text(
              title,
              textAlign: TextAlign.center,
              style: const TextStyle(
                fontSize: 17,
                fontWeight: FontWeight.bold,
                color: darkBlue,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class CoursesPage extends StatelessWidget {
  const CoursesPage({super.key});

  static const List<List<String>> courses = [
    ['Pemrograman Mobile', 'Flutter dan Dart'],
    ['Pemrograman Web', 'HTML, CSS, JavaScript, PHP'],
    ['Pengembangan Perangkat Lunak', 'Siklus pengembangan software'],
  ];

  @override
  Widget build(BuildContext context) {
    return ListView.builder(
      padding: const EdgeInsets.all(20),
      itemCount: courses.length,
      itemBuilder: (context, index) {
        return Card(
          elevation: 0,
          color: Colors.white,
          margin: const EdgeInsets.only(bottom: 12),
          child: ListTile(
            leading: const CircleAvatar(
              backgroundColor: Color(0xFFDCEEFF),
              child: Icon(Icons.menu_book, color: primaryBlue),
            ),
            title: Text(
              courses[index][0],
              style: const TextStyle(fontWeight: FontWeight.bold),
            ),
            subtitle: Text(courses[index][1]),
          ),
        );
      },
    );
  }
}

class ProfilePage extends StatelessWidget {
  const ProfilePage({super.key, required this.profile});

  final StudentProfile profile;

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(20),
      child: Column(
        children: [
          const SizedBox(height: 10),
          CircleAvatar(
            radius: 60,
            backgroundColor: Color(0xFFDCEEFF),
            backgroundImage: profile.photoBytes == null
                ? null
                : MemoryImage(profile.photoBytes!),
            child: profile.photoBytes == null
                ? Text(
                    profile.initials,
                    style: const TextStyle(
                      color: primaryBlue,
                      fontSize: 48,
                      fontWeight: FontWeight.bold,
                    ),
                  )
                : null,
          ),
          const SizedBox(height: 16),
          Text(
            profile.name,
            textAlign: TextAlign.center,
            style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 24),
          _infoTile(Icons.badge, 'NIM', profile.nim),
          _infoTile(Icons.class_, 'Kelas', profile.studentClass),
          _infoTile(Icons.school, 'Program Studi', profile.program),
        ],
      ),
    );
  }

  Widget _infoTile(IconData icon, String label, String value) {
    return Card(
      elevation: 0,
      color: Colors.white,
      margin: const EdgeInsets.only(bottom: 12),
      child: ListTile(
        leading: Icon(icon, color: primaryBlue),
        title: Text(label),
        subtitle: Text(
          value,
          style: const TextStyle(fontWeight: FontWeight.bold, color: darkBlue),
        ),
      ),
    );
  }
}

class DetailScaffold extends StatelessWidget {
  const DetailScaffold({super.key, required this.title, required this.child});

  final String title;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: primaryBlue,
        foregroundColor: Colors.white,
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.bold)),
      ),
      body: child,
    );
  }
}

Widget simpleList(List<List<String>> items, IconData icon, Color iconColor) {
  return ListView.builder(
    padding: const EdgeInsets.all(20),
    itemCount: items.length,
    itemBuilder: (context, index) {
      return Card(
        elevation: 0,
        color: Colors.white,
        margin: const EdgeInsets.only(bottom: 12),
        child: ListTile(
          leading: Icon(icon, color: iconColor, size: 32),
          title: Text(
            items[index][0],
            style: const TextStyle(fontWeight: FontWeight.bold),
          ),
          subtitle: Text(items[index][1]),
        ),
      );
    },
  );
}

class FlutterPage extends StatelessWidget {
  const FlutterPage({super.key});

  @override
  Widget build(BuildContext context) {
    return DetailScaffold(
      title: 'Flutter',
      child: simpleList(
        const [
          ['Apa itu Flutter', 'Framework UI multiplatform dari Google'],
          ['Bahasa Dart', 'Bahasa pemrograman yang digunakan Flutter'],
          ['Widget', 'Seluruh tampilan di Flutter tersusun dari widget'],
          ['Hot Reload', 'Perubahan kode tampil tanpa menjalankan ulang'],
        ],
        Icons.code,
        Colors.blue,
      ),
    );
  }
}

class CoursesMenuPage extends StatelessWidget {
  const CoursesMenuPage({super.key});

  @override
  Widget build(BuildContext context) {
    return DetailScaffold(
      title: 'Courses',
      child: simpleList(
        const [
          ['Pemrograman Perangkat Bergerak', 'Semester 3'],
          ['Pemrograman Web', 'Semester 3'],
          ['Pengembangan Perangkat Lunak', 'Semester 3'],
          ['Komputasi Numerik', 'Semester 2'],
          ['Struktur Data', 'Semester 2'],
          ['Rekayasa Kebutuhan', 'Semester 2'],
          ['Perancangan Perangkat Lunak', 'Semester 1'],
          ['Basis Data', 'Semester 1'],
          ['Dasar Pemrograman', 'Semester 1'],
        ],
        Icons.school,
        Colors.orange,
      ),
    );
  }
}

class MaterialsPage extends StatelessWidget {
  const MaterialsPage({super.key});

  @override
  Widget build(BuildContext context) {
    return DetailScaffold(
      title: 'Materials',
      child: simpleList(
        const [
          ['Pertemuan 1 Pemrograman Web', 'HTML dan CSS dasar'],
          ['Pertemuan 2 Pemrograman Web', 'JavaScript dan DOM'],
          ['Pertemuan 3 Pemrograman Web', 'PHP dan MySQL'],
          ['Pertemuan 1 PPB', 'Pengenalan Flutter dan instalasi'],
          ['Pertemuan 2 PPB', 'Widget dasar dan layout'],
          ['Pertemuan 3 PPB', 'StatefulWidget dan setState()'],
        ],
        Icons.menu_book,
        Colors.green,
      ),
    );
  }
}

class AssignmentsPage extends StatelessWidget {
  const AssignmentsPage({super.key});

  @override
  Widget build(BuildContext context) {
    return DetailScaffold(
      title: 'Assignments',
      child: simpleList(
        const [
          ['Tugas 1 Pemrograman Web', 'Hackaton Web - Selesai'],
          [
            'Tugas Project Akhir Pemrograman Web',
            'Pengajuan Proposal - Selesai',
          ],
          ['Tugas 1 PPB', 'Instalasi Flutter - Selesai'],
          ['Tugas 2 PPB', 'Student Dashboard - Dikerjakan'],
        ],
        Icons.assignment,
        Colors.deepPurple,
      ),
    );
  }
}

class GradesPage extends StatelessWidget {
  const GradesPage({super.key});

  @override
  Widget build(BuildContext context) {
    return DetailScaffold(
      title: 'Grades',
      child: simpleList(
        const [
          ['Pemrograman Perangkat Bergerak', 'Nilai: A'],
          ['Pemrograman Web', 'Nilai: A'],
          ['Pengembangan Perangkat Lunak', 'Nilai: A'],
          ['Komputasi Numerik', 'Nilai: A'],
          ['Struktur Data', 'Nilai: AB'],
          ['Rekayasa Kebutuhan', 'Nilai: A'],
          ['Perancangan Perangkat Lunak', 'Nilai: A'],
          ['Basis Data', 'Nilai: AB'],
          ['Dasar Pemrograman', 'Nilai: B'],
        ],
        Icons.grade,
        Colors.pink,
      ),
    );
  }
}
