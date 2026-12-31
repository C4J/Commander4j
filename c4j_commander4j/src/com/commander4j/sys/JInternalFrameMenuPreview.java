
package com.commander4j.sys;

/**
 * @author David Garratt
 *
 * Project Name : Commander4j
 *
 * Filename     : JInternalFrameMenuPreview.java
 *
 * Package Name : com.commander4j.sys
 *
 * License      : GNU General Public License
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * http://www.commander4j.com/website/license.html.
 *
 */

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;
import javax.swing.JTree;
import javax.swing.ToolTipManager;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.commander4j.db.JDBLanguage;
import com.commander4j.db.JDBModule;
import com.commander4j.gui.JButton4j;
import com.commander4j.gui.JScrollPane4j;
import com.commander4j.gui.JToolBar4j;

/**
 * The JInternalFrameMenuPreview class shows the desktop menu tree as another
 * user would see it. It is opened from the User Admin screen for the selected
 * user, so that group membership can be checked without logging in as that
 * user.
 * <p>
 * It is display only and self contained:
 * <ul>
 * <li>nothing can be launched from it;</li>
 * <li>it only reads from the database, with the previewed user id passed as a
 * query parameter;</li>
 * <li>it does not touch Common.userList, the permissions of the logged in user,
 * the main menu tree or the pull down menu bar.</li>
 * </ul>
 * The tree is built with the same SQL statement as the real menu
 * (JInternalFrameMenuTree.buildMenuTree), so it follows the same rules. Captions
 * are shown in the language of the logged in user, not the previewed user.
 *
 * @see com.commander4j.sys.JInternalFrameMenuTree JInternalFrameMenuTree
 * @see com.commander4j.sys.JInternalFrameUserAdmin JInternalFrameUserAdmin
 */
public class JInternalFrameMenuPreview extends JInternalFrame
{
	private static final long serialVersionUID = 1;
	private final Logger logger = LogManager.getLogger(JInternalFrameMenuPreview.class);
	private final int screenHeight = 600;
	private final int screenWidth = 300;
	private final String previewUserID;
	private JDBLanguage lang = new JDBLanguage(Common.selectedHostID, Common.sessionID);
	private JButton4j btnClose;
	private JButton4j btnCollapseAll;
	private JButton4j btnCollapseNode;
	private JButton4j btnExpandAll;
	private JButton4j btnExpandNode;
	private JButton4j btnRefresh;
	private JToolBar4j jtreeToolbar;
	private JTree tree;

	public class MenuPreviewRenderer extends DefaultTreeCellRenderer
	{
		private static final long serialVersionUID = 1;

		public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded, boolean leaf, int row, boolean hasFocus)
		{

			Component component = super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);

			if (sel)
			{
				component.setForeground(Common.color_tree_selected_foreground);
				component.setBackground(Common.color_tree_selected_background);
				component.setFont(Common.font_tree_selected);
			}
			else
			{
				component.setForeground(Common.color_text_label_std);
				component.setBackground(Common.color_tree_background);
				component.setFont(Common.font_tree);
			}

			setOpaque(true);

			JMenuOption nodeInfo = (JMenuOption) ((DefaultMutableTreeNode) value).getUserObject();

			setIcon(JDBModule.getModuleIcon24x24(nodeInfo.iconFilename, nodeInfo.moduleType));
			setToolTipText(nodeInfo.hint);

			return component;
		}

		// Always reserve the width of the bold (selected) font. The tree lays a node out
		// before it is selected, so a plain-width cell would truncate the bold text with "...".
		@Override
		public Dimension getPreferredSize()
		{
			Dimension size = super.getPreferredSize();
			String text = getText();

			if ((size != null) && (text != null))
			{
				int boldWidth = getFontMetrics(Common.font_tree_selected).stringWidth(text);
				int currentWidth = getFontMetrics(getFont()).stringWidth(text);

				if (boldWidth > currentWidth)
				{
					size.width = size.width + (boldWidth - currentWidth);
				}
			}

			return size;
		}
	}

	public JInternalFrameMenuPreview(String userID)
	{
		super();

		previewUserID = userID;

		setTitle(lang.get("lbl_Menu_For") + " [" + previewUserID + "]");
		setResizable(true);
		setClosable(true);
		setMaximizable(false);
		setIconifiable(true);
		setFont(Common.font_std);
		setDefaultCloseOperation(JInternalFrame.DISPOSE_ON_CLOSE);

		setSize(screenWidth + Common.LFTreeMenuAdjustWidth, screenHeight + Common.LFTreeMenuAdjustHeight);

		tree = new JTree(new DefaultTreeModel(loadMenuTree()));
		tree.setOpaque(true);
		tree.setCellRenderer(new MenuPreviewRenderer());
		tree.setRowHeight(27);
		tree.setBackground(Common.color_tree_background);
		tree.setFont(Common.font_tree);
		tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
		ToolTipManager.sharedInstance().registerComponent(tree);

		// Deliberately no mouse listener: nothing is launched from the preview.

		JScrollPane4j treeview = new JScrollPane4j(tree);
		treeview.setVerticalScrollBarPolicy(JScrollPane4j.VERTICAL_SCROLLBAR_AS_NEEDED);
		treeview.setHorizontalScrollBarPolicy(JScrollPane4j.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		treeview.getViewport().setOpaque(true);
		treeview.getViewport().setBackground(Common.color_tree_background);

		getContentPane().add(treeview, BorderLayout.CENTER);

		ButtonHandler buttonhandler = new ButtonHandler();

		jtreeToolbar = new JToolBar4j();
		jtreeToolbar.setOrientation(0);
		jtreeToolbar.setFloatable(false);

		btnExpandAll = createToolbarButton(Common.icon_expand_all_16x16, "Expand all menu items", buttonhandler);
		btnExpandNode = createToolbarButton(Common.icon_expand_node_16x16, "Expand selected menu branch", buttonhandler);
		btnCollapseAll = createToolbarButton(Common.icon_collapse_all_16x16, "Collapse menu tree", buttonhandler);
		btnCollapseNode = createToolbarButton(Common.icon_collapse_node_16x16, "Collapse selected menu branch", buttonhandler);
		btnRefresh = createToolbarButton(Common.icon_refresh_16x16, "Reload the menu for user " + previewUserID, buttonhandler);

		jtreeToolbar.add(btnExpandAll);
		jtreeToolbar.add(btnExpandNode);
		jtreeToolbar.add(btnCollapseAll);
		jtreeToolbar.add(btnCollapseNode);
		jtreeToolbar.addSeparator();
		jtreeToolbar.add(btnRefresh);

		// Close sits on its own at the right hand end of the toolbar.
		btnClose = createToolbarButton(Common.icon_close_16x16, lang.get("btn_Close"), buttonhandler);
		jtreeToolbar.add(Box.createHorizontalGlue());
		jtreeToolbar.add(btnClose);

		getContentPane().add(jtreeToolbar, BorderLayout.NORTH);

		addInternalFrameListener(new InternalFrameAdapter()
		{
			public void internalFrameClosed(InternalFrameEvent e)
			{
				ToolTipManager.sharedInstance().unregisterComponent(tree);
			}
		});

		setVisible(true);
	}

	private JButton4j createToolbarButton(Icon icon, String hint, ActionListener listener)
	{
		JButton4j button = new JButton4j(icon);
		button.addActionListener(listener);
		button.setToolTipText(hint);
		button.setSize(30, 30);
		button.setMaximumSize(new Dimension(30, 30));
		button.setMinimumSize(new Dimension(30, 30));
		button.setPreferredSize(new Dimension(30, 30));
		return button;
	}

	/**
	 * Builds a new tree for the previewed user. Every call re-reads the database,
	 * so the Refresh button picks up group changes made since the frame opened.
	 */
	private DefaultMutableTreeNode loadMenuTree()
	{
		JMenuOption menuOption = new JMenuOption(Common.selectedHostID, Common.sessionID);
		menuOption.clear();
		menuOption.menuID = "MAIN";
		menuOption.description = "Main Menu";
		menuOption.hint = menuOption.description;
		menuOption.moduleType = "MENU";

		DefaultMutableTreeNode top = new DefaultMutableTreeNode(menuOption);

		try
		{
			loadMenuLevel("root", top);
		}
		catch (Exception ex)
		{
			logger.error("Unable to load menu preview for user [" + previewUserID + "] " + ex.getMessage());
			JOptionPane.showMessageDialog(Common.mainForm, ex.getMessage(), lang.get("err_Error"), JOptionPane.ERROR_MESSAGE);
		}

		return top;
	}

	/**
	 * Same statement and the same recursion as JInternalFrameMenuTree.buildMenuTree,
	 * but the user id parameter is the previewed user and nothing is added to the
	 * pull down menu bar. Each level is read and closed before its sub menus are
	 * read, so only one statement is open at a time.
	 */
	private void loadMenuLevel(String menuID, DefaultMutableTreeNode node) throws Exception
	{
		List<JMenuOption> options = new ArrayList<JMenuOption>();

		String sql = Common.hostList.getHost(Common.selectedHostID).getSqlstatements().getSQL("JInternalFrameMenuTree.buildMenuTree");

		try (PreparedStatement stmt = Common.hostList.getHost(Common.selectedHostID).getConnection(Common.sessionID).prepareStatement(sql))
		{
			stmt.setString(1, menuID);
			stmt.setString(2, previewUserID);
			stmt.setFetchSize(25);

			try (ResultSet rs = stmt.executeQuery())
			{
				while (rs.next())
				{
					JMenuOption menuOption = new JMenuOption(Common.selectedHostID, Common.sessionID);
					menuOption.clear();
					menuOption.load(rs);
					options.add(menuOption);
				}
			}
		}

		for (JMenuOption menuOption : options)
		{
			DefaultMutableTreeNode newnode = new DefaultMutableTreeNode(menuOption);
			node.add(newnode);

			if (menuOption.moduleType.equals("MENU"))
			{
				loadMenuLevel(menuOption.moduleID, newnode);
			}
		}
	}

	/**
	 * Reloads the tree and re-opens the branches which were open before.
	 */
	private void refresh()
	{
		Set<String> expanded = new HashSet<String>();
		String selected = "";

		for (int row = 0; row < tree.getRowCount(); row++)
		{
			if (tree.isExpanded(row))
			{
				expanded.add(getPathKey(tree.getPathForRow(row)));
			}
		}

		if (tree.getSelectionPath() != null)
		{
			selected = getPathKey(tree.getSelectionPath());
		}

		tree.setModel(new DefaultTreeModel(loadMenuTree()));

		// Rows are added as branches open, so the row count is re-read on every pass.
		for (int row = 0; row < tree.getRowCount(); row++)
		{
			TreePath path = tree.getPathForRow(row);
			String key = getPathKey(path);

			if (expanded.contains(key))
			{
				tree.expandRow(row);
			}

			if (key.equals(selected))
			{
				tree.setSelectionPath(path);
			}
		}
	}

	private String getPathKey(TreePath path)
	{
		StringBuilder key = new StringBuilder();

		for (Object element : path.getPath())
		{
			JMenuOption nodeInfo = (JMenuOption) ((DefaultMutableTreeNode) element).getUserObject();
			key.append("/").append(nodeInfo.moduleID);
		}

		return key.toString();
	}

	private void expandAll(boolean expand)
	{
		TreeNode root = (TreeNode) tree.getModel().getRoot();

		expandAll(new TreePath(root), expand);
	}

	private void expandAll(TreePath parent, boolean expand)
	{
		if (parent == null)
		{
			return;
		}

		TreeNode node = (TreeNode) parent.getLastPathComponent();

		for (Enumeration<?> e = node.children(); e.hasMoreElements();)
		{
			TreeNode n = (TreeNode) e.nextElement();
			expandAll(parent.pathByAddingChild(n), expand);
		}

		// Expansion or collapse must be done bottom-up
		if (expand)
		{
			tree.expandPath(parent);
		}
		else
		{
			tree.collapsePath(parent);
		}
	}

	public class ButtonHandler implements ActionListener
	{
		public void actionPerformed(ActionEvent event)
		{
			if (event.getSource() == btnExpandAll)
			{
				expandAll(true);
			}
			if (event.getSource() == btnCollapseAll)
			{
				expandAll(false);
			}
			if (event.getSource() == btnExpandNode)
			{
				expandAll(tree.getSelectionPath(), true);
			}
			if (event.getSource() == btnCollapseNode)
			{
				expandAll(tree.getSelectionPath(), false);
			}
			if (event.getSource() == btnRefresh)
			{
				refresh();
			}
			if (event.getSource() == btnClose)
			{
				dispose();
			}
		}
	}

}
