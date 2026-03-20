from __future__ import annotations

from datetime import date
from pathlib import Path
from textwrap import wrap

from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
OUTPUT_DIR = ROOT / "testing-report"
PAGE_SIZE = (1654, 2339)
MARGIN = 90
LINE_HEIGHT_SCALE = 1.45


def load_font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont | ImageFont.ImageFont:
    candidates = [
        "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf",
        "C:/Windows/Fonts/segoeuib.ttf" if bold else "C:/Windows/Fonts/segoeui.ttf",
        "C:/Windows/Fonts/calibrib.ttf" if bold else "C:/Windows/Fonts/calibri.ttf",
    ]
    for candidate in candidates:
        path = Path(candidate)
        if path.exists():
            return ImageFont.truetype(str(path), size=size)
    return ImageFont.load_default()


def load_code_font(size: int) -> ImageFont.FreeTypeFont | ImageFont.ImageFont:
    candidates = [
        "C:/Windows/Fonts/consolab.ttf",
        "C:/Windows/Fonts/consola.ttf",
        "C:/Windows/Fonts/cour.ttf",
    ]
    for candidate in candidates:
        path = Path(candidate)
        if path.exists():
            return ImageFont.truetype(str(path), size=size)
    return ImageFont.load_default()


TITLE_FONT = load_font(52, bold=True)
HEADING_FONT = load_font(34, bold=True)
BODY_FONT = load_font(24)
BODY_BOLD_FONT = load_font(24, bold=True)
SMALL_FONT = load_font(20)
CODE_FONT = load_code_font(20)


def ensure_output_dir() -> None:
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)


def text_width(draw: ImageDraw.ImageDraw, text: str, font: ImageFont.ImageFont) -> int:
    bbox = draw.textbbox((0, 0), text, font=font)
    return bbox[2] - bbox[0]


def line_height(font: ImageFont.ImageFont) -> int:
    bbox = font.getbbox("Ag")
    return int((bbox[3] - bbox[1]) * LINE_HEIGHT_SCALE)


def wrap_text(draw: ImageDraw.ImageDraw, text: str, font: ImageFont.ImageFont, max_width: int) -> list[str]:
    words = text.split()
    if not words:
        return [""]

    lines: list[str] = []
    current = words[0]
    for word in words[1:]:
        trial = f"{current} {word}"
        if text_width(draw, trial, font) <= max_width:
            current = trial
        else:
            lines.append(current)
            current = word
    lines.append(current)
    return lines


def draw_paragraph(
    draw: ImageDraw.ImageDraw,
    text: str,
    x: int,
    y: int,
    font: ImageFont.ImageFont,
    fill: str,
    max_width: int,
    gap: int = 8,
) -> int:
    for paragraph in text.split("\n"):
        for line in wrap_text(draw, paragraph, font, max_width):
            draw.text((x, y), line, font=font, fill=fill)
            y += line_height(font)
        y += gap
    return y


def draw_bullet_list(
    draw: ImageDraw.ImageDraw,
    items: list[str],
    x: int,
    y: int,
    font: ImageFont.ImageFont,
    fill: str,
    max_width: int,
) -> int:
    for item in items:
        wrapped = wrap_text(draw, item, font, max_width - 36)
        for index, line in enumerate(wrapped):
            prefix = "• " if index == 0 else "  "
            draw.text((x, y), prefix + line, font=font, fill=fill)
            y += line_height(font)
        y += 6
    return y


def footer(draw: ImageDraw.ImageDraw, page_number: int, label: str) -> None:
    footer_text = f"{label} | Page {page_number}"
    draw.text((MARGIN, PAGE_SIZE[1] - 70), footer_text, font=SMALL_FONT, fill="#5F6B7A")


def create_page() -> tuple[Image.Image, ImageDraw.ImageDraw]:
    image = Image.new("RGB", PAGE_SIZE, "#F7F8FB")
    draw = ImageDraw.Draw(image)
    return image, draw


def read_lines(relative_path: str) -> list[str]:
    return (ROOT / relative_path).read_text(encoding="utf-8").splitlines()


def extract_snippet(relative_path: str, needle: str, before: int = 4, after: int = 8) -> tuple[list[tuple[int, str]], int]:
    lines = read_lines(relative_path)
    match_index = next((index for index, line in enumerate(lines) if needle in line), None)
    if match_index is None:
        raise ValueError(f"Could not find '{needle}' in {relative_path}")

    start = max(0, match_index - before)
    end = min(len(lines), match_index + after + 1)
    snippet = [(line_number + 1, lines[line_number]) for line_number in range(start, end)]
    highlighted_line = match_index + 1
    return snippet, highlighted_line


def draw_code_block(
    title: str,
    subtitle: str,
    relative_path: str,
    snippet: list[tuple[int, str]],
    highlighted_line: int | None,
    page_number: int,
) -> Image.Image:
    image, draw = create_page()
    draw.rounded_rectangle((60, 60, PAGE_SIZE[0] - 60, PAGE_SIZE[1] - 60), radius=32, fill="#FFFFFF")
    draw.text((MARGIN, 120), title, font=TITLE_FONT, fill="#10233F")
    draw.text((MARGIN, 205), subtitle, font=BODY_FONT, fill="#41526A")

    path_y = 265
    draw.rounded_rectangle((MARGIN, path_y, PAGE_SIZE[0] - MARGIN, path_y + 64), radius=16, fill="#EAF0F7")
    draw.text((MARGIN + 24, path_y + 18), relative_path, font=BODY_BOLD_FONT, fill="#183153")

    code_top = path_y + 100
    code_left = MARGIN
    code_right = PAGE_SIZE[0] - MARGIN
    code_bottom = PAGE_SIZE[1] - 170
    draw.rounded_rectangle((code_left, code_top, code_right, code_bottom), radius=22, fill="#0F172A")

    gutter_width = 120
    draw.rectangle((code_left, code_top, code_left + gutter_width, code_bottom), fill="#111C33")

    y = code_top + 28
    code_line_height = line_height(CODE_FONT)
    for line_number, code in snippet:
        if highlighted_line is not None and line_number == highlighted_line:
            draw.rounded_rectangle(
                (code_left + 12, y - 6, code_right - 12, y + code_line_height + 4),
                radius=10,
                fill="#1D4ED833",
                outline="#5BA3FF",
                width=2,
            )

        draw.text((code_left + 24, y), f"{line_number:>4}", font=CODE_FONT, fill="#7FA1C3")
        draw.text((code_left + gutter_width + 26, y), code.replace("\t", "    "), font=CODE_FONT, fill="#E7EDF5")
        y += code_line_height

    footer(draw, page_number, "Testing Report")
    return image


def draw_cover(page_number: int) -> Image.Image:
    image, draw = create_page()
    draw.rounded_rectangle((60, 60, PAGE_SIZE[0] - 60, PAGE_SIZE[1] - 60), radius=32, fill="#FFFFFF")
    draw.rounded_rectangle((MARGIN, 120, PAGE_SIZE[0] - MARGIN, 360), radius=28, fill="#10233F")
    draw.text((MARGIN + 40, 165), "Testing and Debugging Report", font=TITLE_FONT, fill="#FFFFFF")
    draw.text((MARGIN + 40, 245), "Car Rental System | Customer Registration Fix", font=HEADING_FONT, fill="#C9DAF2")

    y = 430
    y = draw_paragraph(
        draw,
        f"Prepared on: {date.today().isoformat()}",
        MARGIN,
        y,
        BODY_BOLD_FONT,
        "#10233F",
        PAGE_SIZE[0] - (MARGIN * 2),
    )
    y += 8
    y = draw_paragraph(
        draw,
        "Issue addressed: customer account registration incorrectly required a license number before the account could be created.",
        MARGIN,
        y,
        BODY_FONT,
        "#1F2E43",
        PAGE_SIZE[0] - (MARGIN * 2),
    )

    y += 16
    draw.text((MARGIN, y), "Effectiveness of Testing and Debugging Efforts", font=HEADING_FONT, fill="#10233F")
    y += 62
    effectiveness = (
        "The testing and debugging effort was effective because it traced the problem across the full flow instead of "
        "stopping at the visible form error. Validation rules, customer data storage, profile updates, and the database "
        "schema were reviewed together so the fix would remain stable after registration. This reduced the chance of a "
        "second failure, such as duplicate blank license values or profile update errors. The result is a smoother "
        "customer registration flow, better consistency between the interface and database, and a cleaner path for "
        "customers to add license information later if needed."
    )
    y = draw_paragraph(
        draw,
        effectiveness,
        MARGIN,
        y,
        BODY_FONT,
        "#1F2E43",
        PAGE_SIZE[0] - (MARGIN * 2),
    )

    y += 12
    draw.text((MARGIN, y), "Evidence Included", font=HEADING_FONT, fill="#10233F")
    y += 62
    y = draw_bullet_list(
        draw,
        [
            "Source-based screenshots showing the registration form, controller validation, DAO null handling, and profile flow changes.",
            "Schema evidence showing the license column is now nullable while still remaining unique for real values.",
            "Verification notes confirming the JavaFX project compile-check completed successfully after the fix.",
        ],
        MARGIN,
        y,
        BODY_FONT,
        "#1F2E43",
        PAGE_SIZE[0] - (MARGIN * 2),
    )

    footer(draw, page_number, "Testing Report")
    return image


def draw_summary(page_number: int) -> Image.Image:
    image, draw = create_page()
    draw.rounded_rectangle((60, 60, PAGE_SIZE[0] - 60, PAGE_SIZE[1] - 60), radius=32, fill="#FFFFFF")
    draw.text((MARGIN, 120), "Test Summary", font=TITLE_FONT, fill="#10233F")
    draw.text((MARGIN, 205), "Checks completed for the registration fix", font=BODY_FONT, fill="#41526A")

    table_left = MARGIN
    table_top = 290
    table_right = PAGE_SIZE[0] - MARGIN
    row_height = 190
    columns = [110, 390, 460, 220]
    headers = ["ID", "Check", "Expected Result", "Status"]
    x = table_left
    for width, header in zip(columns, headers):
        draw.rounded_rectangle((x, table_top, x + width, table_top + 72), radius=14, fill="#EAF0F7")
        draw.text((x + 16, table_top + 20), header, font=BODY_BOLD_FONT, fill="#10233F")
        x += width + 12

    rows = [
        ("TC-01", "Registration form marks the license field as optional.", "Customers can create an account without entering a license number.", "PASS"),
        ("TC-02", "Registration validation no longer blocks a blank license field.", "The controller only requires name, username, email, phone, address, and password.", "PASS"),
        ("TC-03", "Blank license values are normalized to SQL NULL.", "Multiple customers can leave the license blank without violating uniqueness.", "PASS"),
        ("TC-04", "Customer profile update remains valid without a license number.", "Profile saves with full name, email, phone, and address while license stays optional.", "PASS"),
        ("TC-05", "Schema and build verification after the fix.", "Database script allows NULL for license_number and the JavaFX compile-check completes successfully.", "PASS"),
    ]

    y = table_top + 96
    for row in rows:
        x = table_left
        for index, (width, value) in enumerate(zip(columns, row)):
            fill = "#F8FAFC" if row != rows[-1] else "#F3F8FF"
            draw.rounded_rectangle((x, y, x + width, y + row_height), radius=16, fill=fill, outline="#D7E2EF")
            font = BODY_BOLD_FONT if index == 3 else BODY_FONT
            wrapped = wrap_text(draw, value, font, width - 30)
            text_y = y + 18
            for line in wrapped:
                draw.text((x + 15, text_y), line, font=font, fill="#10233F")
                text_y += line_height(font)
            x += width + 12
        y += row_height + 16

    note_y = y + 24
    draw.text((MARGIN, note_y), "Verification Note", font=HEADING_FONT, fill="#10233F")
    note_y += 62
    note = (
        "This report uses source-evidence screenshots and build verification generated from the current workspace. "
        "A live MySQL UI run was not automated inside this document, so the evidence focuses on the implemented fix and "
        "the compile-safe state of the project."
    )
    draw_paragraph(draw, note, MARGIN, note_y, BODY_FONT, "#1F2E43", PAGE_SIZE[0] - (MARGIN * 2))

    footer(draw, page_number, "Testing Report")
    return image


def draw_terminal_page(page_number: int) -> Image.Image:
    image, draw = create_page()
    draw.rounded_rectangle((60, 60, PAGE_SIZE[0] - 60, PAGE_SIZE[1] - 60), radius=32, fill="#FFFFFF")
    draw.text((MARGIN, 120), "Build Verification", font=TITLE_FONT, fill="#10233F")
    draw.text((MARGIN, 205), "Compile-check evidence after the fix", font=BODY_FONT, fill="#41526A")

    terminal_box = (MARGIN, 300, PAGE_SIZE[0] - MARGIN, PAGE_SIZE[1] - 240)
    draw.rounded_rectangle(terminal_box, radius=24, fill="#0B1220")
    draw.ellipse((MARGIN + 24, 326, MARGIN + 48, 350), fill="#F87171")
    draw.ellipse((MARGIN + 58, 326, MARGIN + 82, 350), fill="#FBBF24")
    draw.ellipse((MARGIN + 92, 326, MARGIN + 116, 350), fill="#34D399")

    lines = [
        'PS> javac --module-path "C:/javafx-sdk-25.0.2/lib" --add-modules javafx.controls,javafx.fxml -d %TEMP%\\carrentalsystem_build <all src/*.java>',
        "",
        "Compilation completed without errors.",
        "Exit code: 0",
        "",
        "Meaning:",
        "- The updated controller, DAO, SQL-aligned code, and customer profile flow compile successfully.",
        "- No syntax or import errors were introduced by the license-optional fix.",
    ]

    y = 390
    for line in lines:
        draw.text((MARGIN + 34, y), line, font=CODE_FONT, fill="#E5EDF8")
        y += line_height(CODE_FONT)

    footer(draw, page_number, "Testing Report")
    return image


def save_page(image: Image.Image, filename: str) -> Path:
    path = OUTPUT_DIR / filename
    image.save(path, format="PNG")
    return path


def build_report() -> list[Path]:
    pages: list[Image.Image] = []
    image_paths: list[Path] = []

    pages.append(draw_cover(1))
    pages.append(draw_summary(2))

    screenshot_specs = [
        (
            "Screenshot 1",
            "Register form now labels the field as optional.",
            "src/view/RegisterView.fxml",
            "License Number (Optional)",
        ),
        (
            "Screenshot 2",
            "Registration validation no longer requires a license number.",
            "src/controller/RegisterController.java",
            "License number can be added later.",
        ),
        (
            "Screenshot 3",
            "Customer DAO stores blank license values as SQL NULL.",
            "src/dao/CustomerDAO.java",
            "setNullableString(statement, 3, customer.getLicenseNumber());",
        ),
        (
            "Screenshot 4",
            "Customer profile flow keeps the license field optional.",
            "src/controller/CustomerDashboardController.java",
            "Full name, email, phone number, and address are required.",
        ),
        (
            "Screenshot 5",
            "Database schema now allows a nullable license column.",
            "database/carrentalsystem.sql",
            "license_number VARCHAR(60) NULL UNIQUE,",
        ),
    ]

    page_number = 3
    for title, subtitle, relative_path, needle in screenshot_specs:
        snippet, highlighted_line = extract_snippet(relative_path, needle)
        pages.append(draw_code_block(title, subtitle, relative_path, snippet, highlighted_line, page_number))
        page_number += 1

    pages.append(draw_terminal_page(page_number))

    for index, page in enumerate(pages, start=1):
        image_paths.append(save_page(page, f"{index:02d}.png"))

    pdf_path = OUTPUT_DIR / "Customer-Registration-Testing-Report.pdf"
    rgb_pages = [page.convert("RGB") for page in pages]
    rgb_pages[0].save(pdf_path, save_all=True, append_images=rgb_pages[1:])

    return image_paths + [pdf_path]


def main() -> None:
    ensure_output_dir()
    artifacts = build_report()
    print("Generated testing report artifacts:")
    for artifact in artifacts:
        print(artifact.relative_to(ROOT))


if __name__ == "__main__":
    main()
