package com.commander4j.sys;

/**
 * @author David Garratt
 *
 * Project Name : Commander4j
 *
 * Filename     : JInternalFrameUserAdmin.java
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
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.PreparedStatement;

import javax.swing.BorderFactory;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;

import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTable;

import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.BevelBorder;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

import com.commander4j.db.JDBLanguage;
import com.commander4j.db.JDBQuery;
import com.commander4j.db.JDBUser;
import com.commander4j.db.JDBUserReport;
import com.commander4j.gui.JButton4j;
import com.commander4j.gui.JComboBox4j;
import com.commander4j.gui.JDesktopPane4j;
import com.commander4j.gui.JLabel4j_status;
import com.commander4j.gui.JLabel4j_std;
import com.commander4j.gui.JMenu4j;
import com.commander4j.gui.JMenuItem4j;
import com.commander4j.gui.JScrollPane4j;
import com.commander4j.gui.JSpinner4j;
import com.commander4j.gui.JTable4j;
import com.commander4j.gui.JTextField4j;
import com.commander4j.tablemodel.JDBUsersTableModel;
import com.commander4j.util.JExcel;
import com.commander4j.util.JHelp;
import com.commander4j.util.JUtility;
import javax.swing.SwingConstants;
import java.awt.Color;
import com.commander4j.gui.JCheckBox4j;
import com.commander4j.gui.JToggleButton4j;



public class JInternalFrameUserAdmin extends javax.swing.JInternalFrame
{

	private JLabel4j_std lbl_UserID;
	private JTextField4j jTextFieldUserID;
	private JButton4j jButtonAdd;
	private JButton4j jButtonClear;
	private JButton4j jButtonClose;
	private JButton4j jButtonDelete;
	private JButton4j jButtonExcel;
	private JButton4j jButtonExport;
	private JButton4j jButtonHelp;
	private JButton4j jButtonPermissions;
	private JButton4j jButtonPreview;
	private JButton4j jButtonPrint;
	private JButton4j jButtonSearch;
	private JButton4j jButtonRename;
	private JButton4j jButtonUpdate;
	private JDBLanguage lang = new JDBLanguage(Common.selectedHostID, Common.sessionID);
	private JDesktopPane4j jDesktopPane1;
	private JScrollPane4j jScrollPane2;
	private String luser_id;
	private JTable4j jTable1;
	private JLabel4j_status jStatusText = new JLabel4j_status();
	private JComboBox4j<String> jComboBoxSortBy;
	private JComboBox4j<String> jComboBoxLanguage;
	private JLabel4j_std jLabelLanguage = new JLabel4j_std();
	private JComboBox4j<String> jComboBoxEnabled;
	private JComboBox4j<String> jComboBoxLocked;
	private JComboBox4j<String> jComboBoxPasswordExpires;
	private JComboBox4j<String> jComboBoxAccountExpires;
	private JLabel4j_std jLabelEnabled = new JLabel4j_std();
	private JLabel4j_std jLabelLocked = new JLabel4j_std();
	private JLabel4j_std jLabelPasswordExpires = new JLabel4j_std();
	private JLabel4j_std jLabelAccountExpires = new JLabel4j_std();
	private static final String[] yesNoFilter = new String[] { "", "Y", "N" };
	private PreparedStatement listStatement;
	private String schemaName = Common.hostList.getHost(Common.selectedHostID).getDatabaseParameters().getjdbcDatabaseSchema();
	private JLabel4j_std jLabelLimit = new JLabel4j_std();
	private JLabel4j_std jLabelSortBy = new JLabel4j_std();
	private JCheckBox4j jCheckBoxLimit = new JCheckBox4j();
	private JSpinner4j jSpinnerLimit = new JSpinner4j();
	private JToggleButton4j jToggleButtonSequence = new JToggleButton4j();

	private static final long serialVersionUID = 1;

	public JInternalFrameUserAdmin()
	{
		super();

		initGUI();

		final JHelp help = new JHelp();
		help.enableHelpOnButton(jButtonHelp, JUtility.getHelpSetIDforModule("FRM_ADMIN_USERS"));

		Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
		Rectangle window = getBounds();
		setLocation((screen.width - window.width) / 2, (screen.height - window.height) / 2);

		// The Close button and the title bar close box both end up here.
		addInternalFrameListener(new InternalFrameAdapter()
		{
			public void internalFrameClosed(InternalFrameEvent e)
			{
				JDBQuery.closeStatement(listStatement);
			}
		});

		setSequence(jToggleButtonSequence.isSelected());

		search();
	}

	private String getSelectedUserId()
	{
		String result = "";

		int row = jTable1.getSelectedRow();
		if (row >= 0)
		{
			result = jTable1.getValueAt(row, JDBUsersTableModel.UserID_Col).toString();
		}

		return result;
	}

	private void addrecord()
	{
		JDBUser u = new JDBUser(Common.selectedHostID, Common.sessionID);

		luser_id = JOptionPane.showInputDialog(Common.mainForm, lang.get("dlg_User_Create"));
		if (luser_id != null)
		{
			if (luser_id.equals("") == false)
			{
				luser_id = luser_id.toUpperCase();

				u.setUserId(luser_id);
				// if (u.create(luser_id, "password", "", true, true, false,
				// "EN", false, "") == false)
				if (u.isValidUserId())
				{
					JUtility.errorBeep();
					JOptionPane.showMessageDialog(Common.mainForm, "UserId already exists", lang.get("err_Error"), JOptionPane.ERROR_MESSAGE);
				}
				else
				{
					JLaunchMenu.runDialog("FRM_ADMIN_USER_EDIT", luser_id);
				}
				refresh(luser_id);
			}
		}
	}

	private void copyrecord()
	{
		String oldUserID = getSelectedUserId();

		if (oldUserID.equals("") == false)
		{
			JDBUser u = new JDBUser(Common.selectedHostID, Common.sessionID);

			String newUserID = JUtility.replaceNullStringwithBlank(JOptionPane.showInputDialog(Common.mainForm, lang.get("dlg_User_Create")));

			if (newUserID.equals("") == false)
			{
				newUserID = newUserID.toUpperCase();

				if (u.copyTo(oldUserID, newUserID, Common.userList.getUser(Common.sessionID).getUserId()) == false)
				{
					JUtility.errorBeep();
					JOptionPane.showMessageDialog(Common.mainForm, u.getErrorMessage(), lang.get("err_Error"), JOptionPane.ERROR_MESSAGE);
					refresh(oldUserID);
				}
				else
				{
					JLaunchMenu.runDialog("FRM_ADMIN_USER_EDIT", newUserID);
					refresh(newUserID);
				}
			}
		}
	}

	private void delete()
	{
		luser_id = getSelectedUserId();
		if (luser_id.equals("") == false)
		{
			if ((luser_id.equals(Common.userList.getUser(Common.sessionID).getUserId()) == false) && (luser_id.toLowerCase().equals("interface") == false))
			{
				int n = JOptionPane.showConfirmDialog(Common.mainForm, lang.get("dlg_User_Delete") + " " + luser_id, lang.get("dlg_Confirm"), JOptionPane.YES_NO_OPTION, 0, Common.icon_confirm_16x16);
				if (n == 0)
				{
					JDBUser u = new JDBUser(Common.selectedHostID, Common.sessionID);
					u.delete(luser_id, Common.userList.getUser(Common.sessionID).getUserId());
					refresh("");
				}
			}
			else
			{
				JUtility.errorBeep();
				JOptionPane.showMessageDialog(null, "Cannot delete user " + luser_id + " !", "Information", JOptionPane.WARNING_MESSAGE, Common.icon_confirm_16x16);
			}
		}
	}

	private void permissions()
	{
		luser_id = getSelectedUserId();
		if (luser_id.equals("") == false)
		{
			JLaunchMenu.runForm("FRM_ADMIN_USER_PERM", luser_id);
		}
	}

	private void preview()
	{
		// Display only menu tree for the selected user - see JInternalFrameMenuPreview.
		luser_id = getSelectedUserId();
		if (luser_id.equals("") == false)
		{
			JLaunchMenu.runForm("FRM_ADMIN_USER_PREVIEW", luser_id);
		}
	}

	private void rename()
	{
		String luser_id_from = getSelectedUserId();
		if (luser_id_from.equals("") == false)
		{
			String luser_id_to = new String();
			luser_id_to = JOptionPane.showInputDialog(Common.mainForm, "Rename to user id", luser_id_from);
			if (luser_id_to != null)
			{
				if (luser_id_to.equals("") == false)
				{
					luser_id_to = luser_id_to.toUpperCase();
					JDBUser u = new JDBUser(Common.selectedHostID, Common.sessionID);
					u.setUserId(luser_id_from);
					if (u.renameTo(luser_id_to) == false)
					{
						JUtility.errorBeep();
						JOptionPane.showMessageDialog(Common.mainForm, u.getErrorMessage(), lang.get("err_Error"), JOptionPane.ERROR_MESSAGE);
						refresh(luser_id_from);
					}
					else
					{
						JDBUserReport userReport = new JDBUserReport(Common.selectedHostID, Common.sessionID);
						userReport.updateUserID(luser_id_from, luser_id_to);
						userReport = null;
						refresh(luser_id_to);
					}
				}
			}
		}
	}

	private void print()
	{
		// The report is filled from the same query as the table, so it follows the
		// criteria, sort order and limit currently set on the screen.
		PreparedStatement temp = buildSQLr();
		JLaunchReport.runReport("RPT_USERS3", null, "", temp, "");
		JDBQuery.closeStatement(temp);
	}

	private void lock()
	{
		luser_id = getSelectedUserId();
		if (luser_id.equals("") == false)
		{
			JDBUser user = new JDBUser(Common.selectedHostID, Common.sessionID);
			user.getUserProperties(luser_id);
			user.lock(luser_id, Common.userList.getUser(Common.sessionID).getUserId());
			user.update();
			refresh(luser_id);
		}
	}

	private void unlock()
	{
		luser_id = getSelectedUserId();
		if (luser_id.equals("") == false)
		{
			JDBUser user = new JDBUser(Common.selectedHostID, Common.sessionID);
			user.getUserProperties(luser_id);
			user.unlock(Common.userList.getUser(Common.sessionID).getUserId());
			user.update();
			refresh(luser_id);
		}
	}

	private void editRecord()
	{
		luser_id = getSelectedUserId();
		if (luser_id.equals("") == false)
		{
			JLaunchMenu.runDialog("FRM_ADMIN_USER_EDIT", luser_id);
			refresh(luser_id);
		}
	}

	private void excel()
	{
		JDBUser user = new JDBUser(Common.selectedHostID, Common.sessionID);
		JExcel export = new JExcel();
		PreparedStatement temp = buildSQLr();
		export.saveAs("users.xls", user.getUsersDataResultSet(temp), Common.mainForm);
		JDBQuery.closeStatement(temp);
	}

	private void export()
	{
		JDBUser user = new JDBUser(Common.selectedHostID, Common.sessionID);
		JExcel export = new JExcel();
		export.saveAs("user_permissions.xls", user.getUserPermissionsResultSet(), Common.mainForm);
	}

	private void initGUI()
	{
		try
		{
			this.setPreferredSize(new java.awt.Dimension(273, 474));
			this.setBounds(0, 0, 905, 574);
			setVisible(true);
			this.setClosable(true);
			this.setTitle("User Admin");
			this.setIconifiable(true);

			jDesktopPane1 = new JDesktopPane4j();

			this.getContentPane().add(jDesktopPane1, BorderLayout.CENTER);
			jDesktopPane1.setPreferredSize(new java.awt.Dimension(235, 269));
			jDesktopPane1.setLayout(null);
			
			jScrollPane2 = new JScrollPane4j(JScrollPane4j.Table);
			jDesktopPane1.add(jScrollPane2);
			jScrollPane2.setBounds(10, 187, 878, 330);
			jScrollPane2.setBorder(BorderFactory.createEtchedBorder(BevelBorder.LOWERED));
			
			jStatusText.setBounds(10, 517, 878, 20);
			jDesktopPane1.add(jStatusText);

			TableModel jTable1Model = new DefaultTableModel(new String[][]
			{
					{ "One", "Two" },
					{ "Three", "Four" } }, new String[]
			{ "Column 1", "Column 2" });
			jTable1 = new JTable4j();
			jTable1.setDefaultRenderer(Object.class, Common.renderer_table);
			jScrollPane2.setViewportView(jTable1);
			jTable1.setModel(jTable1Model);
			jTable1.setToolTipText(lang.get("lbl_Table_Hint"));
			jTable1.addMouseListener(new MouseAdapter()
			{
				public void mouseClicked(MouseEvent evt)
				{
					if (evt.getClickCount() == 2)
					{
						if (Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_EDIT") == true)
						{
							editRecord();
						}
					}
				}
			});

			final JPopupMenu popupMenu = new JPopupMenu();
			addPopup(jTable1, popupMenu);

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_search_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						search();
					}
				});
				newItemMenuItem.setText(lang.get("btn_Search"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_clear_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						clearFilter();
					}
				});
				newItemMenuItem.setText(lang.get("btn_Clear_Filter"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_add_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						addrecord();
					}
				});
				newItemMenuItem.setText(lang.get("btn_Add"));
				newItemMenuItem.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_ADD"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_delete_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						delete();
					}
				});
				newItemMenuItem.setText(lang.get("btn_Delete"));
				newItemMenuItem.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_DELETE"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_edit_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						editRecord();
					}
				});
				newItemMenuItem.setText(lang.get("btn_Edit"));
				newItemMenuItem.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_EDIT"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_permissions_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						permissions();
					}
				});
				newItemMenuItem.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_PERM"));
				newItemMenuItem.setText(lang.get("btn_Permissions"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_home_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						preview();
					}
				});
				newItemMenuItem.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_PREVIEW"));
				newItemMenuItem.setText(lang.get("btn_Preview"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_rename_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						rename();
					}
				});
				newItemMenuItem.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_RENAME"));
				newItemMenuItem.setText(lang.get("btn_Rename"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_copy_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						copyrecord();
					}
				});
				newItemMenuItem.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_COPY"));
				newItemMenuItem.setText(lang.get("btn_Copy"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_print_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						print();
					}
				});
				newItemMenuItem.setText(lang.get("btn_Print"));
				newItemMenuItem.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("RPT_USERS3"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenuItem4j newItemMenuItem = new JMenuItem4j(Common.icon_XLS_16x16);
				newItemMenuItem.addActionListener(new ActionListener()
				{
					public void actionPerformed(final ActionEvent e)
					{
						excel();
					}
				});
				newItemMenuItem.setText(lang.get("btn_Excel"));
				popupMenu.add(newItemMenuItem);
			}

			{
				final JMenu4j accountMenu = new JMenu4j();
				accountMenu.setText(lang.get("lbl_User_Account"));
				accountMenu.setIcon(Common.icon_user_16x16);
				popupMenu.add(accountMenu);

				{
					final JMenuItem4j newItemMenuItem = new JMenuItem4j();
					newItemMenuItem.addActionListener(new ActionListener()
					{
						public void actionPerformed(final ActionEvent e)
						{
							lock();
						}
					});
					newItemMenuItem.setText(lang.get("lbl_User_Account_Lock"));
					accountMenu.add(newItemMenuItem);
				}

				{
					final JMenuItem4j newItemMenuItem = new JMenuItem4j();
					newItemMenuItem.addActionListener(new ActionListener()
					{
						public void actionPerformed(final ActionEvent e)
						{
							unlock();
						}
					});
					newItemMenuItem.setText(lang.get("lbl_User_Account_Unlock"));
					accountMenu.add(newItemMenuItem);
				}
			}

			{
				final JMenu4j sortByMenu = new JMenu4j();
				sortByMenu.setText(lang.get("lbl_Sort_By"));
				popupMenu.add(sortByMenu);

				// One entry per Common.usersSortBy element, in the same order.
				final String[] sortByCaptions = new String[]
				{ lang.get("lbl_User_ID"), lang.get("lbl_Language"), lang.get("lbl_User_Account_Enabled"), lang.get("lbl_User_Account_Locked"), lang.get("lbl_User_Account_Last_Logon"), lang.get("lbl_User_Account_Expires") };

				for (int x = 0; x < Common.usersSortBy.length; x++)
				{
					final String sortFields = Common.usersSortBy[x];
					final JMenuItem4j newItemMenuItem = new JMenuItem4j();
					newItemMenuItem.addActionListener(new ActionListener()
					{
						public void actionPerformed(final ActionEvent e)
						{
							sortBy(sortFields);
						}
					});
					newItemMenuItem.setText(x < sortByCaptions.length ? sortByCaptions[x] : sortFields);
					sortByMenu.add(newItemMenuItem);
				}
			}

			jButtonSearch = new JButton4j(Common.icon_search_16x16);
			jDesktopPane1.add(jButtonSearch);
			jButtonSearch.setText(lang.get("btn_Search"));
			jButtonSearch.setBounds(10, 112, 125, 32);
			jButtonSearch.setMnemonic(lang.getMnemonicChar());
			jButtonSearch.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					search();
				}
			});

			jButtonClear = new JButton4j(Common.icon_clear_16x16);
			jDesktopPane1.add(jButtonClear);
			jButtonClear.setText(lang.get("btn_Clear_Filter"));
			jButtonClear.setBounds(136, 112, 125, 32);
			jButtonClear.setMnemonic(lang.getMnemonicChar());
			jButtonClear.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					clearFilter();
				}
			});

			jButtonAdd = new JButton4j(Common.icon_add_16x16);
			jDesktopPane1.add(jButtonAdd);
			jButtonAdd.setText(lang.get("btn_Add"));
			jButtonAdd.setBounds(261, 112, 125, 32);
			jButtonAdd.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_ADD"));
			jButtonAdd.setMnemonic(lang.getMnemonicChar());
			jButtonAdd.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					addrecord();
				}
			});

			jButtonDelete = new JButton4j(Common.icon_delete_16x16);
			jDesktopPane1.add(jButtonDelete);
			jButtonDelete.setText(lang.get("btn_Delete"));
			jButtonDelete.setBounds(387, 112, 125, 32);
			jButtonDelete.setMnemonic(lang.getMnemonicChar());
			jButtonDelete.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_DELETE"));
			jButtonDelete.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					delete();

				}
			});

			jButtonUpdate = new JButton4j(Common.icon_edit_16x16);
			jDesktopPane1.add(jButtonUpdate);
			jButtonUpdate.setText(lang.get("btn_Edit"));
			jButtonUpdate.setBounds(512, 112, 125, 32);
			jButtonUpdate.setMnemonic(lang.getMnemonicChar());
			jButtonUpdate.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_EDIT"));
			jButtonUpdate.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					editRecord();
				}
			});

			jButtonClose = new JButton4j(Common.icon_close_16x16);
			jDesktopPane1.add(jButtonClose);
			jButtonClose.setText(lang.get("btn_Close"));
			jButtonClose.setBounds(763, 145, 125, 32);
			jButtonClose.setMnemonic(lang.getMnemonicChar());
			jButtonClose.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					JDBQuery.closeStatement(listStatement);
					dispose();
				}
			});

			jButtonPermissions = new JButton4j(Common.icon_permissions_16x16);
			jDesktopPane1.add(jButtonPermissions);
			jButtonPermissions.setText(lang.get("btn_Permissions"));
			jButtonPermissions.setBounds(10, 145, 125, 32);
			jButtonPermissions.setMnemonic(lang.getMnemonicChar());
			jButtonPermissions.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_PERM"));
			jButtonPermissions.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					permissions();
				}
			});

			jButtonPreview = new JButton4j(Common.icon_home_16x16);
			jDesktopPane1.add(jButtonPreview);
			jButtonPreview.setText(lang.get("btn_Preview"));
			jButtonPreview.setBounds(136, 145, 125, 32);
			jButtonPreview.setMnemonic(lang.getMnemonicChar());
			jButtonPreview.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_PREVIEW"));
			jButtonPreview.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					preview();
				}
			});

			jButtonPrint = new JButton4j(Common.icon_report_16x16);
			jDesktopPane1.add(jButtonPrint);
			jButtonPrint.setText(lang.get("btn_Print"));
			jButtonPrint.setBounds(261, 145, 125, 32);
			jButtonPrint.setMnemonic(lang.getMnemonicChar());
			jButtonPrint.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("RPT_USERS3"));
			jButtonPrint.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					print();
				}
			});

			jButtonExport = new JButton4j(Common.icon_export_16x16);
			jDesktopPane1.add(jButtonExport);
			jButtonExport.setText(lang.get("btn_Export"));
			jButtonExport.setBounds(387, 145, 125, 32);
			jButtonExport.setMnemonic(lang.getMnemonicChar());
			jButtonExport.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_PERM_EXPORT"));
			jButtonExport.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					export();
				}
			});

			jButtonRename = new JButton4j(Common.icon_rename_16x16);
			jDesktopPane1.add(jButtonRename);
			jButtonRename.setText(lang.get("btn_Rename"));
			jButtonRename.setMnemonic(lang.getMnemonicChar());
			jButtonRename.setBounds(637, 112, 125, 32);
			jButtonRename.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_RENAME"));
			jButtonRename.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					rename();
				}
			});

			jButtonHelp = new JButton4j(Common.icon_help_16x16);
			jDesktopPane1.add(jButtonHelp);
			jButtonHelp.setText(lang.get("btn_Help"));
			jButtonHelp.setBounds(637, 145, 125, 32);
			jButtonHelp.setMnemonic(lang.getMnemonicChar());

			jButtonExcel = new JButton4j(Common.icon_XLS_16x16);
			jButtonExcel.addActionListener(new ActionListener()
			{
				public void actionPerformed(final ActionEvent e)
				{
					excel();

				}
			});

			jButtonExcel.setText(lang.get("btn_Excel"));
			jButtonExcel.setMnemonic(lang.getMnemonicChar());
			jButtonExcel.setBounds(512, 145, 125, 32);
			jDesktopPane1.add(jButtonExcel);

			JButton4j jButtonCopy = new JButton4j(Common.icon_copy_16x16);
			jButtonCopy.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent e)
				{
					copyrecord();
				}
			});
			jButtonCopy.setText(lang.get("btn_Copy"));
			jButtonCopy.setMnemonic(lang.getMnemonicChar());
			jButtonCopy.setEnabled(Common.userList.getUser(Common.sessionID).isModuleAllowed("FRM_ADMIN_USER_COPY"));
			jButtonCopy.setBounds(763, 112, 125, 32);
			jDesktopPane1.add(jButtonCopy);
			
			ComboBoxModel<String> jComboBoxSortByModel = new DefaultComboBoxModel<String>(Common.usersSortBy);
			jComboBoxSortBy = new JComboBox4j<String>();
			jDesktopPane1.add(jComboBoxSortBy);
			jComboBoxSortBy.setModel(jComboBoxSortByModel);
			jComboBoxSortBy.setBounds(168, 78, 282, 22);
			jComboBoxSortBy.setMaximumRowCount(Common.usersSortBy.length);

			jLabelSortBy.setText(lang.get("lbl_Sort_By"));
			jLabelSortBy.setHorizontalAlignment(SwingConstants.TRAILING);
			jLabelSortBy.setBounds(8, 78, 150, 22);
			jDesktopPane1.add(jLabelSortBy);


			lbl_UserID = new JLabel4j_std();
			lbl_UserID.setText(lang.get("lbl_User_ID"));
			lbl_UserID.setHorizontalAlignment(SwingConstants.TRAILING);
			lbl_UserID.setFocusTraversalKeysEnabled(false);
			lbl_UserID.setBounds(8, 12, 115, 22);
			jDesktopPane1.add(lbl_UserID);
			
			jTextFieldUserID = new JTextField4j(JDBUser.field_user_id);
			jTextFieldUserID.setPreferredSize(new Dimension(100, 20));
			jTextFieldUserID.setDisabledTextColor(Color.BLACK);
			jTextFieldUserID.setBounds(128, 12, 150, 22);
			jTextFieldUserID.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					search();
				}
			});
			jDesktopPane1.add(jTextFieldUserID);

			jLabelLanguage.setText(lang.get("lbl_Language"));
			jLabelLanguage.setHorizontalAlignment(SwingConstants.TRAILING);
			jLabelLanguage.setBounds(8, 45, 115, 22);
			jDesktopPane1.add(jLabelLanguage);

			// Same list as the Language Admin screen, plus a blank entry meaning "all languages".
			jComboBoxLanguage = new JComboBox4j<String>();
			jComboBoxLanguage.setModel(new DefaultComboBoxModel<String>(Common.languages));
			jComboBoxLanguage.addItem("");
			jComboBoxLanguage.setSelectedItem("");
			jComboBoxLanguage.setMaximumRowCount(Common.languages.length + 1);
			jComboBoxLanguage.setBounds(128, 45, 72, 22);
			jDesktopPane1.add(jComboBoxLanguage);

			// Y/N criteria - blank means "don't filter on this flag".
			jLabelEnabled.setText(lang.get("lbl_User_Account_Enabled"));
			jLabelEnabled.setHorizontalAlignment(SwingConstants.TRAILING);
			jLabelEnabled.setBounds(290, 12, 105, 22);
			jDesktopPane1.add(jLabelEnabled);

			jComboBoxEnabled = new JComboBox4j<String>();
			jComboBoxEnabled.setModel(new DefaultComboBoxModel<String>(yesNoFilter));
			jComboBoxEnabled.setSelectedItem("Y");
			jComboBoxEnabled.setBounds(400, 12, 50, 22);
			jDesktopPane1.add(jComboBoxEnabled);

			jLabelLocked.setText(lang.get("lbl_User_Account_Locked"));
			jLabelLocked.setHorizontalAlignment(SwingConstants.TRAILING);
			jLabelLocked.setBounds(290, 45, 105, 22);
			jDesktopPane1.add(jLabelLocked);

			jComboBoxLocked = new JComboBox4j<String>();
			jComboBoxLocked.setModel(new DefaultComboBoxModel<String>(yesNoFilter));
			jComboBoxLocked.setSelectedItem("");
			jComboBoxLocked.setBounds(400, 45, 50, 22);
			jDesktopPane1.add(jComboBoxLocked);

			jLabelPasswordExpires.setText(lang.get("lbl_User_Account_Password_Expires"));
			jLabelPasswordExpires.setHorizontalAlignment(SwingConstants.TRAILING);
			jLabelPasswordExpires.setBounds(470, 12, 130, 22);
			jDesktopPane1.add(jLabelPasswordExpires);

			jComboBoxPasswordExpires = new JComboBox4j<String>();
			jComboBoxPasswordExpires.setModel(new DefaultComboBoxModel<String>(yesNoFilter));
			jComboBoxPasswordExpires.setSelectedItem("");
			jComboBoxPasswordExpires.setBounds(605, 12, 50, 22);
			jDesktopPane1.add(jComboBoxPasswordExpires);

			jLabelAccountExpires.setText(lang.get("lbl_User_Account_Expires"));
			jLabelAccountExpires.setHorizontalAlignment(SwingConstants.TRAILING);
			jLabelAccountExpires.setBounds(470, 45, 130, 22);
			jDesktopPane1.add(jLabelAccountExpires);

			jComboBoxAccountExpires = new JComboBox4j<String>();
			jComboBoxAccountExpires.setModel(new DefaultComboBoxModel<String>(yesNoFilter));
			jComboBoxAccountExpires.setSelectedItem("");
			jComboBoxAccountExpires.setBounds(605, 45, 50, 22);
			jDesktopPane1.add(jComboBoxAccountExpires);

			jLabelLimit.setText(lang.get("lbl_Limit"));
			jLabelLimit.setHorizontalAlignment(SwingConstants.TRAILING);
			jLabelLimit.setBounds(476, 78, 70, 22);
			jDesktopPane1.add(jLabelLimit);

			jCheckBoxLimit.setSelected(true);
			jCheckBoxLimit.setBounds(550, 79, 21, 21);
			jDesktopPane1.add(jCheckBoxLimit);
			
			JSpinner4j.NumberEditor ne = new JSpinner4j.NumberEditor(jSpinnerLimit);
			jSpinnerLimit.setEditor(ne);
			jSpinnerLimit.setValue(1000);
			jSpinnerLimit.setBounds(587, 78, 68, 22);
			jDesktopPane1.add(jSpinnerLimit);
			
			jToggleButtonSequence.setBounds(450, 78, 22, 22);
			jDesktopPane1.add(jToggleButtonSequence);
			jToggleButtonSequence.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					setSequence(jToggleButtonSequence.isSelected());
				}
			});

		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	/**
	 * Puts the search criteria back to the values the screen opens with, then
	 * runs the search again (as the Clear Filter button does on the other screens).
	 */
	private void clearFilter()
	{
		jTextFieldUserID.setText("");
		jComboBoxLanguage.setSelectedItem("");
		jComboBoxEnabled.setSelectedItem("Y");
		jComboBoxLocked.setSelectedItem("");
		jComboBoxPasswordExpires.setSelectedItem("");
		jComboBoxAccountExpires.setSelectedItem("");
		jComboBoxSortBy.setSelectedIndex(0);
		jToggleButtonSequence.setSelected(false);
		setSequence(jToggleButtonSequence.isSelected());
		jCheckBoxLimit.setSelected(true);
		jSpinnerLimit.setValue(1000);

		search();
	}

	private void search()
	{
		refresh(getSelectedUserId());
	}

	private void refresh(String defaultitem)
	{
		buildSQL();
		populateList(defaultitem);
	}

	private void buildSQL()
	{

		JDBQuery.closeStatement(listStatement);

		listStatement = buildSQLr();
	}

	private PreparedStatement buildSQLr()
	{

		PreparedStatement result;
		JDBQuery query = new JDBQuery(Common.selectedHostID, Common.sessionID);
		query.clear();
		query.addText(JUtility.substSchemaName(schemaName, "select * from {schema}SYS_USERS"));
		query.addParamtoSQL("upper(user_id) like ", "%"+jTextFieldUserID.getText().trim().toUpperCase()+"%");
		query.addParamtoSQL("language_id = ", (String) jComboBoxLanguage.getSelectedItem());
		// The flag columns are nullable; coalesce to the same defaults JDBUser applies
		// so the filter agrees with what the table shows.
		query.addParamtoSQL("coalesce(account_enabled,'Y') = ", (String) jComboBoxEnabled.getSelectedItem());
		query.addParamtoSQL("coalesce(account_locked,'N') = ", (String) jComboBoxLocked.getSelectedItem());
		query.addParamtoSQL("coalesce(password_expires,'N') = ", (String) jComboBoxPasswordExpires.getSelectedItem());
		query.addParamtoSQL("coalesce(account_expires,'N') = ", (String) jComboBoxAccountExpires.getSelectedItem());

		query.appendSort(jComboBoxSortBy.getSelectedItem().toString(), jToggleButtonSequence.isSelected());
		query.applyRestriction(jCheckBoxLimit.isSelected(), Common.hostList.getHost(Common.selectedHostID).getDatabaseParameters().getjdbcDatabaseSelectLimit(), jSpinnerLimit.getValue());

		query.bindParams();

		result = query.getPreparedStatement();
		return result;

	}

	private void populateList(String defaultitem)
	{
		JDBUser users = new JDBUser(Common.selectedHostID, Common.sessionID);

		JDBUsersTableModel usertable = new JDBUsersTableModel(users.getUsersDataResultSet(listStatement));
		TableRowSorter<JDBUsersTableModel> sorter = new TableRowSorter<JDBUsersTableModel>(usertable);

		jTable1.setRowSorter(sorter);
		jTable1.setModel(usertable);

		jScrollPane2.setViewportView(jTable1);
		JUtility.scrolltoHomePosition(jScrollPane2);

		jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		TableColumn col = jTable1.getColumnModel().getColumn(JDBUsersTableModel.UserID_Col);
		// JTable4j is AUTO_RESIZE_OFF - these total 855 to fit the 878 wide
		// scroll pane (less border and vertical scroll bar) with no horizontal bar.
		col.setPreferredWidth(100);
		col = jTable1.getColumnModel().getColumn(JDBUsersTableModel.Comment_Col);
		col.setPreferredWidth(290);
		col = jTable1.getColumnModel().getColumn(JDBUsersTableModel.Language_Col);
		col.setPreferredWidth(60);
		col = jTable1.getColumnModel().getColumn(JDBUsersTableModel.Enabled_Col);
		col.setPreferredWidth(55);
		col = jTable1.getColumnModel().getColumn(JDBUsersTableModel.Locked_Col);
		col.setPreferredWidth(55);
		col = jTable1.getColumnModel().getColumn(JDBUsersTableModel.LastLogon_Col);
		col.setPreferredWidth(120);
		col = jTable1.getColumnModel().getColumn(JDBUsersTableModel.AccountExpires_Col);
		col.setPreferredWidth(55);
		col = jTable1.getColumnModel().getColumn(JDBUsersTableModel.ExpiryDate_Col);
		col.setPreferredWidth(120);

		jScrollPane2.repaint();

		JUtility.setResultRecordCountColour(jStatusText, jCheckBoxLimit.isSelected(), Integer.valueOf(jSpinnerLimit.getValue().toString()), usertable.getRowCount());

		selectUser(defaultitem);

	}

	/**
	 * Re-select (and scroll to) a user after the table has been reloaded - the
	 * table equivalent of the old JList setSelectedIndex / ensureIndexIsVisible.
	 */
	private void selectUser(String userid)
	{
		if (JUtility.replaceNullStringwithBlank(userid).equals("") == false)
		{
			TableModel model = jTable1.getModel();

			for (int row = 0; row < model.getRowCount(); row++)
			{
				if (userid.equalsIgnoreCase(String.valueOf(model.getValueAt(row, JDBUsersTableModel.UserID_Col))))
				{
					final int viewRow = jTable1.convertRowIndexToView(row);

					if (viewRow >= 0)
					{
						jTable1.setRowSelectionInterval(viewRow, viewRow);

						// Scroll once the new model has been laid out.
						SwingUtilities.invokeLater(new Runnable()
						{
							public void run()
							{
								if (viewRow < jTable1.getRowCount())
								{
									jTable1.scrollRectToVisible(jTable1.getCellRect(viewRow, 0, true));
								}
							}
						});
					}
					break;
				}
			}
		}
	}

	private void setSequence(boolean descending)
	{
		if (jToggleButtonSequence.isSelected())
		{
			jToggleButtonSequence.setToolTipText("Descending");
			jToggleButtonSequence.setIcon(Common.icon_descending_16x16);
		}
		else
		{
			jToggleButtonSequence.setToolTipText("Ascending");
			jToggleButtonSequence.setIcon(Common.icon_ascending_16x16);
		}
	}
	
	private void sortBy(String fieldname)
	{
		jComboBoxSortBy.setSelectedItem(fieldname);
		search();
	}

	
	/**
	 * WindowBuilder generated method.<br>
	 * Please don't remove this method or its invocations.<br>
	 * It used by WindowBuilder to associate the {@link javax.swing.JPopupMenu}
	 * with parent.
	 */
	private static void addPopup(Component component, final JPopupMenu popup)
	{
		component.addMouseListener(new MouseAdapter()
		{
			public void mousePressed(MouseEvent e)
			{
				if (e.isPopupTrigger())
					showMenu(e);
			}

			public void mouseReleased(MouseEvent e)
			{
				if (e.isPopupTrigger())
					showMenu(e);
			}

			private void showMenu(MouseEvent e)
			{
				// A right click does not move the JTable selection by itself, so
				// select the row under the pointer or the menu acts on a stale row.
				if (e.getComponent() instanceof JTable)
				{
					JTable table = (JTable) e.getComponent();
					int row = table.rowAtPoint(e.getPoint());
					if (row >= 0)
					{
						table.setRowSelectionInterval(row, row);
					}
				}
				popup.show(e.getComponent(), e.getX(), e.getY());
			}
		});
	}
}
