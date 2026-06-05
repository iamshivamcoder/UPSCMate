with open(".jules/bolt.md", 'r') as f:
    lines = f.readlines()

new_lines = []
for line in lines:
    if "Added explicit `key` parameters (using unique IDs or `.hashCode()` where IDs were unavailable)" in line:
        new_lines.append(line.replace(" (using unique IDs or `.hashCode()` where IDs were unavailable)", ""))
    elif "where IDs were unavailable" in line:
        pass
    else:
        new_lines.append(line)

with open(".jules/bolt.md", 'w') as f:
    f.writelines(new_lines)
