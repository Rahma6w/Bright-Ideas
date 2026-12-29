// Bright Ideas — Widget Flutter réutilisable (mural_art) de l'interface mobile.
import 'package:flutter/material.dart';
import 'dark_filter.dart';
// Decorative blob, squiggle and sparkles (same drawing as the web version, 350 x 245 units).
class MuralArt extends StatelessWidget {
  const MuralArt({
    super.key,
    this.pink = const Color(0xFFE8449A),
    this.lavender = const Color(0xFFDFCEF6),
    this.gold = const Color(0xFFF5B82E),
    this.line = const Color(0xFF6A35C9),
    this.spark = Colors.white,
    this.opacity = 1,
  });

  final Color pink;
  final Color lavender;
  final Color gold;
  final Color line;
  final Color spark;
  final double opacity;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return IgnorePointer(
      child: Opacity(
        opacity: opacity,
        child: AspectRatio(
          aspectRatio: 350 / 245,
           child: ReInvert(child: CustomPaint(painter: _MuralPainter(pink, lavender, gold, line, spark))),
        ),
      ),
    );
  }
}

/// A card with a coloured top stripe and the art in its bottom-right corner.
class MuralHeader extends StatelessWidget {
  const MuralHeader({super.key, required this.child, this.background = const Color(0xFFF1E8FF), this.artWidth = 150});

  final Widget child;
  final Color background;
  final double artWidth;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return ClipRRect(
      borderRadius: BorderRadius.circular(18),
      child: Container(
        color: background,
        child: Stack(
          children: [
            Positioned(right: 0, bottom: 0, width: artWidth, child: const MuralArt(opacity: 0.85)),
            Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                ReInvert(
                  child: Row(
                    children: const [
                      Expanded(flex: 46, child: SizedBox(height: 5, child: ColoredBox(color: Color(0xFF6A35C9)))),
                      Expanded(flex: 29, child: SizedBox(height: 5, child: ColoredBox(color: Color(0xFFF5B82E)))),
                      Expanded(flex: 25, child: SizedBox(height: 5, child: ColoredBox(color: Color(0xFFE8449A)))),
                    ],
                  ),
                ),
                Padding(padding: const EdgeInsets.all(18), child: child),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

// Classe _MuralPainter : gère l'affichage ou la logique associée.
class _MuralPainter extends CustomPainter {
  _MuralPainter(this.pink, this.lavender, this.gold, this.line, this.spark);

  final Color pink;
  final Color lavender;
  final Color gold;
  final Color line;
  final Color spark;

  @override
  // Méthode paint : traite cette action ou construit l'interface.
  void paint(Canvas canvas, Size size) {
    canvas.scale(size.width / 350, size.height / 245);
    final fill = Paint()..style = PaintingStyle.fill;
    canvas.drawPath(_blobPink(), fill..color = pink.withOpacity(0.23));
    canvas.drawPath(_blobLav(), fill..color = lavender);
    canvas.drawPath(_gold(), fill..color = gold.withOpacity(0.76));
    canvas.drawPath(
      _squig(),
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 4
        ..strokeCap = StrokeCap.round
        ..color = line.withOpacity(0.7),
    );
    canvas.drawPath(_spark1(), fill..color = gold);
    canvas.drawPath(_spark2(), fill..color = line);
    canvas.drawPath(_spark3(), fill..color = spark);
    canvas.drawCircle(const Offset(309, 61), 6, fill..color = pink);
    canvas.drawCircle(const Offset(162, 58), 5, fill..color = line.withOpacity(0.35));
    canvas.drawCircle(const Offset(209, 211), 4, fill..color = pink);
    canvas.drawCircle(const Offset(190, 37), 3, fill..color = pink);
  }

  @override
  bool shouldRepaint(covariant _MuralPainter old) => false;
}

Path _blobPink() {
  final p = Path();
  p.moveTo(188,131);
  p.cubicTo(216,83,261,67,300,87);
  p.cubicTo(346,110,374,104,383,132);
  p.cubicTo(396,171,330,233,263,237);
  p.cubicTo(207,241,155,187,188,131);
  p.close();
  return p;
}

Path _blobLav() {
  final p = Path();
  p.moveTo(112,173);
  p.cubicTo(83,137,107,113,145,102);
  p.cubicTo(200,86,193,23,249,30);
  p.cubicTo(310,39,337,78,319,120);
  p.cubicTo(302,159,255,164,210,178);
  p.cubicTo(168,192,138,205,112,173);
  p.close();
  return p;
}

Path _gold() {
  final p = Path();
  p.moveTo(169,200);
  p.cubicTo(228,191,291,130,342,121);
  p.cubicTo(360,118,368,132,353,142);
  p.cubicTo(314,167,216,238,163,225);
  p.cubicTo(134,218,147,204,169,200);
  p.close();
  return p;
}

Path _squig() {
  final p = Path();
  p.moveTo(155,171);
  p.cubicTo(193,139,244,130,267,95);
  p.cubicTo(308,32,195,43,202,98);
  p.cubicTo(207,140,291,144,329,92);
  return p;
}

Path _spark1() {
  final p = Path();
  p.moveTo(253,39);
  p.cubicTo(264,39,268,34,270,22);
  p.cubicTo(272,34,276,39,287,39);
  p.cubicTo(276,41,272,46,270,57);
  p.cubicTo(268,46,264,41,253,39);
  p.close();
  return p;
}

Path _spark2() {
  final p = Path();
  p.moveTo(113,130);
  p.cubicTo(124,130,128,125,130,113);
  p.cubicTo(132,125,136,130,147,130);
  p.cubicTo(136,132,132,137,130,148);
  p.cubicTo(128,137,124,132,113,130);
  p.close();
  return p;
}

Path _spark3() {
  final p = Path();
  p.moveTo(306,163);
  p.lineTo(309,142);
  p.lineTo(313,162);
  p.lineTo(333,165);
  p.lineTo(313,169);
  p.lineTo(310,189);
  p.lineTo(306,169);
  p.lineTo(286,165);
  p.lineTo(306,163);
  p.close();
  return p;
}

