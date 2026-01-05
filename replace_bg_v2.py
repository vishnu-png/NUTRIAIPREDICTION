import os
import re

target_dir = r"c:\Users\Vishnu\NUTRIAIPREDICTION\app\src\main\res\layout"
# Colors to replace. Case insensitive in regex.
colors_to_replace = [r'#F0FDF4', r'#F8F9FA', r'#F5F3FF', r'#FFFFFF', r'@android:color/white'] 
# Note: #FFFFFF replacement is restricted to likely root elements to avoid button/card issues.

new_bg = 'android:background="@drawable/dashboard_bg"'

def process_file(path):
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    filename = os.path.basename(path)
    is_main_layout = filename.startswith("activity_") or filename.startswith("fragment_")
    
    # 1. Replace specific page background colors (Safe global replace for specific odd colors)
    #    For white, we only replace if it looks like a root attribute (simple heuristic: early in file)
    
    new_content = content
    
    # Regex for android:background="..."
    # We want to find: android:background="VALUE"
    # And if VALUE is in our target list, replace the whole attribute.
    
    def replacer(match):
        val = match.group(1)
        # Check if val matches any of our target colors (case insensitive)
        for c in colors_to_replace:
            if val.lower() == c.lower():
                # Special check for white: only if likely root (first 500 chars?)
                if 'white' in c.lower() or 'ffffff' in c.lower():
                     if match.start() > 600: # detailed heuristic: assume root tag is early
                         return match.group(0) # Don't replace
                return new_bg
        return match.group(0)

    # Regex to find existing background stats
    new_content = re.sub(r'android:background="([^"]+)"', replacer, new_content)
    
    # 2. If no background found AND it's a main layout, insert it.
    if is_main_layout and 'android:background="' not in new_content:
        # Find the first tag open that is not <?xml
        # Look for the first > of the root element
        # Simple heuristic: insert after xmlns:app="..." or similar
        
        if 'xmlns:app=' in new_content:
             new_content = new_content.replace('xmlns:app="http://schemas.android.com/apk/res-auto"', 'xmlns:app="http://schemas.android.com/apk/res-auto"\n    ' + new_bg, 1)
        elif 'xmlns:android=' in new_content:
             new_content = new_content.replace('xmlns:android="http://schemas.android.com/apk/res/android"', 'xmlns:android="http://schemas.android.com/apk/res/android"\n    ' + new_bg, 1)

    if new_content != content:
        print(f"Updated {filename}")
        with open(path, 'w', encoding='utf-8') as f:
            f.write(new_content)

for root, dirs, files in os.walk(target_dir):
    for file in files:
        if file.endswith(".xml"):
            process_file(os.path.join(root, file))
