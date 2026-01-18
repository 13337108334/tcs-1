#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
MySQL密码诊断和修复工具 - 简化版
用于快速诊断MySQL安装和连接问题
"""

import os
import subprocess
import sys


def run_command(cmd, capture_output=True, shell=True):
    """执行系统命令并返回结果"""
    try:
        result = subprocess.run(
            cmd,
            capture_output=capture_output,
            shell=shell,
            text=True,
            timeout=15
        )
        return {
            "success": result.returncode == 0,
            "stdout": result.stdout.strip() if capture_output else None,
            "stderr": result.stderr.strip() if capture_output else None,
            "returncode": result.returncode
        }
    except Exception as e:
        return {
            "success": False,
            "stdout": None,
            "stderr": str(e),
            "returncode": -1
        }


def check_mysql_installed():
    """检查MySQL是否已安装"""
    print("=== 检查MySQL安装状态 ===")
    
    commands = [
        "mysql --version",
        "which mysql",
        "whereis mysql"
    ]
    
    for cmd in commands:
        print(f"\n执行: {cmd}")
        result = run_command(cmd)
        if result["success"]:
            print("✓ 成功:")
            print(f"  {result['stdout']}")
        else:
            print("✗ 失败:")
            if result["stderr"]:
                print(f"  {result['stderr']}")


def check_mysql_running():
    """检查MySQL是否正在运行"""
    print("\n=== 检查MySQL运行状态 ===")
    
    commands = [
        "ps aux | grep mysql",
        "netstat -tulpn 2>/dev/null | grep 3306",
        "lsof -i :3306 2>/dev/null"
    ]
    
    for cmd in commands:
        print(f"\n执行: {cmd}")
        result = run_command(cmd)
        if result["success"]:
            print("✓ 成功:")
            lines = result["stdout"].split('\n')
            for line in lines[:5]:  # 只显示前5行
                print(f"  {line}")
            if len(lines) > 5:
                print(f"  ... 还有 {len(lines) - 5} 行")
        else:
            print("✗ 失败:")
            if result["stderr"]:
                print(f"  {result['stderr']}")


def test_mysql_connection(password):
    """测试MySQL连接"""
    print(f"\n=== 测试MySQL连接 (密码: {password}) ===")
    
    commands = [
        f"mysql -uroot -p{password} -e 'SELECT VERSION();' 2>&1",
        f"mysqladmin -uroot -p{password} ping 2>&1"
    ]
    
    for cmd in commands:
        print(f"\n执行: {cmd}")
        result = run_command(cmd)
        if result["success"]:
            print("✓ 连接成功!")
            if result["stdout"]:
                print(f"  {result['stdout']}")
            return True
        else:
            print("✗ 连接失败:")
            if result["stderr"]:
                print(f"  {result['stderr']}")
    
    return False


def check_mysql_brew_info():
    """检查Homebrew安装的MySQL信息"""
    print("\n=== 检查Homebrew MySQL信息 ===")
    
    commands = [
        "brew list --versions mysql",
        "brew info mysql"
    ]
    
    for cmd in commands:
        print(f"\n执行: {cmd}")
        result = run_command(cmd)
        if result["success"]:
            print("✓ 成功:")
            print(f"  {result['stdout']}")
        else:
            print("✗ 失败:")
            if result["stderr"]:
                print(f"  {result['stderr']}")


def main():
    """主函数"""
    print("MySQL密码诊断工具")
    print("=" * 50)
    
    # 1. 检查MySQL安装状态
    check_mysql_installed()
    
    # 2. 检查Homebrew信息
    check_mysql_brew_info()
    
    # 3. 检查MySQL运行状态
    check_mysql_running()
    
    # 4. 测试连接
    test_passwords = ["", "root", "zhangshuai007"]
    
    print("\n" + "=" * 50)
    print("=== 测试不同密码组合 ===")
    
    success = False
    for pwd in test_passwords:
        if test_mysql_connection(pwd):
            print(f"\n🎉 找到正确密码: {pwd}")
            success = True
            break
    
    if not success:
        print("\n⚠️  所有密码尝试都失败了")
        print("\n建议操作:")
        print("1. 确认MySQL服务已安装并运行")
        print("2. 检查是否需要使用sudo权限")
        print("3. 如果MySQL是新安装的，可能需要初始化")
        print("4. 尝试重置MySQL root密码")
    
    print("\n" + "=" * 50)
    print("诊断完成!")


if __name__ == "__main__":
    main()
