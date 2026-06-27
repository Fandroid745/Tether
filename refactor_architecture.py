import os
import shutil

# Maps old specific classes or packages to new packages
# We will use this to update imports and package declarations
CLASS_MAPPING = {
    "com.tether.app.presentation.viewmodel.FeedListViewModel": "com.tether.app.feature.feed.FeedListViewModel",
    "com.tether.app.presentation.viewmodel.ArticleReaderViewModel": "com.tether.app.feature.reader.ArticleReaderViewModel",
    "com.tether.app.presentation.viewmodel.ThemeViewModel": "com.tether.app.feature.settings.ThemeViewModel",
    "com.tether.app.presentation.viewmodel.ExtractionState": "com.tether.app.feature.reader.ExtractionState",
    "com.tether.app.domain.ArticleExtractor": "com.tether.app.core.network.ArticleExtractor"
}

PACKAGE_MAPPING = {
    "com.tether.app.ui.feed": "com.tether.app.feature.feed",
    "com.tether.app.ui.reader": "com.tether.app.feature.reader",
    "com.tether.app.ui.settings": "com.tether.app.feature.settings",
    "com.tether.app.ui.onboarding": "com.tether.app.feature.onboarding",
    "com.tether.app.ui.components": "com.tether.app.core.designsystem.components",
    "com.tether.app.ui.theme": "com.tether.app.core.designsystem.theme",
    "com.tether.app.data.network.model": "com.tether.app.core.network.model",
    "com.tether.app.data.network": "com.tether.app.core.network",
    "com.tether.app.data.repository": "com.tether.app.core.data.repository",
    "com.tether.app.domain.model": "com.tether.app.core.domain.model",
    "com.tether.app.domain.repository": "com.tether.app.core.domain.repository",
    "com.tether.app.utils": "com.tether.app.core.util"
}

BASE_DIRS = [
    "composeApp/src/commonMain/kotlin/com/tether/app",
    "composeApp/src/androidMain/kotlin/com/tether/app",
    "composeApp/src/desktopMain/kotlin/com/tether/app"
]

def get_new_package_and_path(old_package, filename):
    # Check if exact class mapping exists
    exact_class = f"{old_package}.{filename.replace('.kt', '').replace('.android', '').replace('.desktop', '')}"
    if exact_class in CLASS_MAPPING:
        new_class_fqdn = CLASS_MAPPING[exact_class]
        new_package = new_class_fqdn[:new_class_fqdn.rfind('.')]
        return new_package
    
    # Otherwise check package prefix mapping (longest match first)
    for old_pkg in sorted(PACKAGE_MAPPING.keys(), key=len, reverse=True):
        if old_package == old_pkg or old_package.startswith(old_pkg + "."):
            return old_package.replace(old_pkg, PACKAGE_MAPPING[old_pkg])
            
    return old_package

def process_files():
    # 1. Collect all kotlin files
    all_kt_files = []
    for base_dir in BASE_DIRS:
        if not os.path.exists(base_dir): continue
        for root, _, files in os.walk(base_dir):
            for file in files:
                if file.endswith(".kt"):
                    all_kt_files.append(os.path.join(root, file))

    moves = []
    
    # 2. Determine new paths and update package statements
    for filepath in all_kt_files:
        with open(filepath, 'r') as f:
            lines = f.readlines()
            
        old_package = None
        pkg_line_idx = -1
        for i, line in enumerate(lines):
            if line.startswith("package "):
                old_package = line.strip().split(" ")[1]
                pkg_line_idx = i
                break
                
        if old_package:
            new_package = get_new_package_and_path(old_package, os.path.basename(filepath))
            if new_package != old_package:
                lines[pkg_line_idx] = f"package {new_package}\n"
                
                # Determine new path
                rel_base = filepath.split("kotlin/")[0] + "kotlin/"
                new_path = os.path.join(rel_base, new_package.replace(".", "/"), os.path.basename(filepath))
                moves.append((filepath, new_path, lines, old_package, new_package))
            else:
                moves.append((filepath, filepath, lines, old_package, new_package))

    # 3. Update all imports in all files
    for filepath, new_path, lines, old_pkg, new_pkg in moves:
        for i in range(len(lines)):
            line = lines[i]
            if line.startswith("import "):
                import_stmt = line.strip().split(" ")[1]
                
                # Try exact class matching
                if import_stmt in CLASS_MAPPING:
                    lines[i] = line.replace(import_stmt, CLASS_MAPPING[import_stmt])
                    continue
                
                # Try package matching
                for old_p in sorted(PACKAGE_MAPPING.keys(), key=len, reverse=True):
                    if import_stmt == old_p or import_stmt.startswith(old_p + "."):
                        new_import = import_stmt.replace(old_p, PACKAGE_MAPPING[old_p])
                        lines[i] = line.replace(import_stmt, new_import)
                        break
                        
            elif line.startswith("import "): # wildcard or just safe replace
                pass # Already handled
                
        # 4. Write back the file (to temp or new path, but we must handle dirs)
        os.makedirs(os.path.dirname(new_path), exist_ok=True)
        with open(new_path, 'w') as f:
            f.writelines(lines)
            
        if filepath != new_path:
            os.remove(filepath)

    # Clean up empty directories
    for base_dir in BASE_DIRS:
        if not os.path.exists(base_dir): continue
        for root, dirs, files in os.walk(base_dir, topdown=False):
            if not os.listdir(root):
                os.rmdir(root)

if __name__ == "__main__":
    process_files()
    print("Refactoring completed successfully!")
