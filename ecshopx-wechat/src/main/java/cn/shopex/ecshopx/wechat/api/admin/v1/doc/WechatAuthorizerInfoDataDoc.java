/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公众帐号基础信息 data。**menu_type 恒有**；命中 wechat_auth 行（appid+未删除 LIMIT 1，**不过滤 company_id**）时另有 15 键；
 * 未命中 → 仅 {menu_type}。appid 来源：JWT authorizer_appid（trim 空白→null）→ 回退本公司 bind+service_type_info=2 公众号。
 * business_info/miniprograminfo：DB JSON 文本解码（空白/非法 → null）。menu_type：companys.menu_type 映射 all/b2c/platform/standard/in_purchase，
 * 缺失回退产品模型 key（ShopMenuService）。
 */
@Schema(name = "WechatAuthorizerInfoData")
public class WechatAuthorizerInfoDataDoc {

	@Schema(description = "授权方 appid（条件键：命中行才输出）", example = "wx1234567890abcdef")
	public String authorizer_appid;

	@Schema(description = "授权方 appsecret（条件键；直连模式有值）", example = "demo-appsecret")
	public String authorizer_appsecret;

	@Schema(description = "昵称（条件键）", example = "示例公众号")
	public String nick_name;

	@Schema(description = "头像 URL（条件键，可 null）", example = "https://wx.qlogo.cn/mmopen/demo/0")
	public String head_img;

	@Schema(description = "帐号类型（条件键：0 订阅号/1 历史升级订阅号/2 服务号/3 小程序）", example = "2")
	public Integer service_type_info;

	@Schema(description = "认证类型（条件键：-1 未认证/0 微信认证/1 新浪微博/2 腾讯微博/3-5 资质认证细分）", example = "0")
	public Integer verify_type_info;

	@Schema(description = "原始 ID（条件键，可 null）", example = "gh_demo12345678")
	public String user_name;

	@Schema(description = "账号介绍（条件键，小程序用，可 null）", example = "示例小程序介绍")
	public String signature;

	@Schema(description = "主体名称（条件键，可 null）", example = "示例科技有限公司")
	public String principal_name;

	@Schema(description = "微信号（条件键，公众号用，可 null）", example = "demo-wechat-id")
	public String alias;

	@Schema(description = "二维码 URL（条件键，可 null）", example = "https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=demo")
	public String qrcode_url;

	@Schema(description = "授权权限集列表（条件键，逗号分隔字符串，可 null）", example = "1,2,7")
	public String func_info;

	@Schema(description = "是否直连（条件键：1 直连/0 第三方授权）", example = "0")
	public Integer is_direct;

	@Schema(description = "功能开通状况（条件键；DB JSON 解码对象：open_store/open_scan/open_pay/open_card/open_shake 0/1；空白/非法 → null）", example = "{\"open_store\":0,\"open_scan\":0,\"open_pay\":1,\"open_card\":0,\"open_shake\":0}")
	public Object business_info;

	@Schema(description = "小程序配置（条件键；DB JSON 解码，判断是否小程序授权；空白/非法 → null）", example = "{\"network\":{\"RequestDomain\":[\"https://api.example.com\"]}}")
	public Object miniprograminfo;

	@Schema(description = "菜单类型（**恒有**：all/b2c/platform/standard/in_purchase 或产品模型 key 回退）", example = "b2c")
	public String menu_type;
}
